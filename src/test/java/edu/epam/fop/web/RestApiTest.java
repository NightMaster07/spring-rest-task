package edu.epam.fop.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class RestApiTest {

    @Autowired
    MockMvc mvc;

    private ResultActions json(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder b,
                               String body) throws Exception {
        return mvc.perform(b.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private String student(String email) {
        return """
                {"firstName":"Ann","lastName":"Lee","email":"%s","birthDate":"2000-01-01"}""".formatted(email);
    }

    @Test
    void studentCrudAndPaging() throws Exception {
        for (int i = 0; i < 5; i++) {
            json(post("/student"), student("page" + i + "@x.com")).andExpect(status().isCreated());
        }
        mvc.perform(get("/student?size=2&page=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.page").value(1));
        mvc.perform(get("/student"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.page").value(0));

        String body = json(post("/student"), student("crud@x.com")).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(get("/student/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("crud@x.com"));
        json(put("/student/" + id), """
                {"firstName":"Bob","lastName":"Lee","email":"crud@x.com","birthDate":"1999-05-05"}""")
                .andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Bob"));
        mvc.perform(delete("/student/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/student/" + id)).andExpect(status().isNotFound());
        mvc.perform(delete("/student/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void studentErrors() throws Exception {
        json(post("/student"), "{\"firstName\":\"\",\"lastName\":\"x\",\"email\":\"bad\"}")
                .andExpect(status().isBadRequest());
        json(post("/student"), "not json").andExpect(status().isBadRequest());
        json(put("/student/99999"), student("nf@x.com")).andExpect(status().isNotFound());
        json(put("/student/99999"), "{}").andExpect(status().isBadRequest());

        json(post("/student"), student("dup@x.com")).andExpect(status().isCreated());
        json(post("/student"), student("dup@x.com")).andExpect(status().isUnprocessableEntity());
        mvc.perform(get("/student?size=0")).andExpect(status().isBadRequest());
        mvc.perform(get("/student?page=-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/student/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void courseCrudAndErrors() throws Exception {
        String body = json(post("/course"), "{\"title\":\"Java\",\"description\":\"d\",\"credits\":5}")
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");

        json(post("/course"), "{\"title\":\"Java\",\"credits\":5}").andExpect(status().isUnprocessableEntity());
        json(post("/course"), "{\"title\":\"\",\"credits\":0}").andExpect(status().isBadRequest());
        mvc.perform(get("/course/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.credits").value(5));
        json(put("/course/" + id), "{\"title\":\"Java 2\",\"credits\":6}").andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java 2"));
        json(put("/course/99999"), "{\"title\":\"Z\",\"credits\":6}").andExpect(status().isNotFound());
        mvc.perform(get("/course?size=1")).andExpect(status().isOk()).andExpect(jsonPath("$.size").value(1));
        mvc.perform(delete("/course/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/course/" + id)).andExpect(status().isNotFound());
    }
}
