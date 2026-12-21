package com.example.askai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuestionController.class)
class QuestionControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean AnswerService answerService;

    @Test
    void returnsAnswer() throws Exception {
        when(answerService.answer("What is the capital of France?"))
                .thenReturn(new AnswerResponse("Paris.", "claude-opus-5-5"));

        mvc.perform(post("/api/questions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"What is the capital of France?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("Paris."))
                .andExpect(jsonPath("$.model").value("claude-opus-5-5"));
    }

    @Test
    void rejectsBlankQuestion() throws Exception {
        mvc.perform(post("/api/questions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("question must not be blank"));
        verifyNoInteractions(answerService);
    }

    @Test
    void mapsRefusalTo422() throws Exception {
        when(answerService.answer(anyString()))
                .thenThrow(new AnswerRefusedException("The AI declined to answer this question."));

        mvc.perform(post("/api/questions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"something\"}"))
                .andExpect(status().isUnprocessableEntity());
    }
}
