package com.example.askai;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.beta.messages.BetaMessage;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.MessageCreateParams;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

class ClaudeAnswerServiceTest {

    private final AnthropicClient client = mock(AnthropicClient.class, RETURNS_DEEP_STUBS);
    private final AiProperties props = new AiProperties("claude-opus-5-5", 16000, "low", "Be helpful.");
    private final ClaudeAnswerService service = new ClaudeAnswerService(client, props);

    @Test
    void sendsQuestionAndReturnsText() {
        BetaMessage message = mock(BetaMessage.class, RETURNS_DEEP_STUBS);
        when(message.stopReason()).thenReturn(Optional.of(BetaStopReason.END_TURN));
        when(message.model().asString()).thenReturn("claude-opus-5-5");
        when(message.content()).thenReturn(java.util.List.of());
        when(client.beta().messages().create(any(MessageCreateParams.class))).thenReturn(message);

        AnswerResponse response = service.answer("Hi?");

        ArgumentCaptor<MessageCreateParams> captor = ArgumentCaptor.forClass(MessageCreateParams.class);
        org.mockito.Mockito.verify(client.beta().messages()).create(captor.capture());
        MessageCreateParams sent = captor.getValue();
        assertThat(sent.model().asString()).isEqualTo("claude-opus-5-5");
        assertThat(sent.maxTokens()).isEqualTo(16000L);
        assertThat(sent.messages()).hasSize(1);
        assertThat(response.model()).isEqualTo("claude-opus-5-5");
        assertThat(response.answer()).isEmpty();
    }

    @Test
    void throwsOnRefusal() {
        BetaMessage message = mock(BetaMessage.class, RETURNS_DEEP_STUBS);
        when(message.stopReason()).thenReturn(Optional.of(BetaStopReason.REFUSAL));
        when(client.beta().messages().create(any(MessageCreateParams.class))).thenReturn(message);

        assertThatThrownBy(() -> service.answer("..."))
                .isInstanceOf(AnswerRefusedException.class);
    }
}
