package com.example.askai;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.beta.AnthropicBeta;
import com.anthropic.models.beta.messages.BetaContentBlock;
import com.anthropic.models.beta.messages.BetaMessage;
import com.anthropic.models.beta.messages.BetaOutputConfig;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.MessageCreateParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class ClaudeAnswerService implements AnswerService {

    private static final Logger log = LoggerFactory.getLogger(ClaudeAnswerService.class);

    private final AnthropicClient client;
    private final AiProperties props;

    public ClaudeAnswerService(AnthropicClient client, AiProperties props) {
        this.client = client;
        this.props = props;
    }

    @Override
    public AnswerResponse answer(String question) {
        MessageCreateParams params = MessageCreateParams.builder()
                .model(props.model())
                .maxTokens(props.maxTokens())
                .system(props.systemPrompt())
                .outputConfig(BetaOutputConfig.builder()
                        .effort(BetaOutputConfig.Effort.of(props.effort()))
                        .build())
                // If a safety classifier declines, the API retries on a suitable model server-side.
                .fallbacksDefault()
                .addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)
                .addUserMessage(question)
                .build();

        BetaMessage message = client.beta().messages().create(params);

        if (message.stopReason().map(BetaStopReason.REFUSAL::equals).orElse(false)) {
            log.info("Model declined question: {}", message.stopDetails().orElse(null));
            throw new AnswerRefusedException("The AI declined to answer this question.");
        }
        if (message.stopReason().map(BetaStopReason.MAX_TOKENS::equals).orElse(false)) {
            log.warn("Answer truncated at max_tokens={}", props.maxTokens());
        }

        String answer = message.content().stream()
                .flatMap(block -> block.text().stream())
                .map(text -> text.text())
                .collect(Collectors.joining());

        return new AnswerResponse(answer.strip(), message.model().asString());
    }
}
