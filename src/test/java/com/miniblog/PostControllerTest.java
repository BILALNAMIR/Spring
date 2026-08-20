package com.miniblog;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.miniblog.dto.CreatePostRequest;
import com.miniblog.dto.CreateUserRequest;
import com.miniblog.dto.UpdatePostRequest;
import com.miniblog.dto.UserResponse;
import com.miniblog.repository.PostRepository;
import com.miniblog.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    private Long authorId;

    @BeforeEach
    void setUp() throws Exception {
        postRepository.deleteAll();
        userRepository.deleteAll();
        authorId = createUser("ana_dev", "ana@example.com");
    }

    @Test
    void createPost_returns201WithAuthor() throws Exception {
        CreatePostRequest request = new CreatePostRequest("Mi primer post", "Hola mundo", authorId);

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Mi primer post"))
                .andExpect(jsonPath("$.content").value("Hola mundo"))
                .andExpect(jsonPath("$.authorId").value(authorId))
                .andExpect(jsonPath("$.authorUsername").value("ana_dev"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void createPost_withUnknownAuthor_returns404() throws Exception {
        CreatePostRequest request = new CreatePostRequest("Titulo", "Contenido", 999L);

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Usuario no encontrado: 999"));
    }

    @Test
    void updateAndDeletePost_followHttpSemantics() throws Exception {
        CreatePostRequest create = new CreatePostRequest("Borrador", "Texto", authorId);
        MvcResult created = mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(create)))
                .andExpect(status().isCreated())
                .andReturn();

        Long postId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/posts/" + postId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdatePostRequest("Editado", "Nuevo texto"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Editado"));

        mockMvc.perform(get("/api/posts/by-author/" + authorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(postId));

        mockMvc.perform(delete("/api/posts/" + postId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/posts/" + postId))
                .andExpect(status().isNotFound());
    }

    private Long createUser(String username, String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateUserRequest(username, email, "123456"))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), UserResponse.class).id();
    }
}
