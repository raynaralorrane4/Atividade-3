package br.edu.taskmanager.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.taskmanager.dto.TaskRequest;
import br.edu.taskmanager.dto.TaskResponse;
import br.edu.taskmanager.entity.TaskPriority;
import br.edu.taskmanager.entity.TaskStatus;
import br.edu.taskmanager.exception.GlobalExceptionHandler;
import br.edu.taskmanager.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(TaskController.class)
@Import(GlobalExceptionHandler.class)
class TaskControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService service;

    @Test
    void shouldListTasksWithoutFilters() throws Exception {
        when(service.findAll(null, null)).thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(service).findAll(null, null);
    }

    @Test
    void shouldListTasksUsingTitleAndStatusFilters() throws Exception {
        when(service.findAll("copilot", TaskStatus.PENDING))
                .thenReturn(java.util.List.of(new TaskResponse(1L, "GitHub Copilot", null, TaskStatus.PENDING, TaskPriority.LOW)));

        mockMvc.perform(get("/api/tasks").param("title", "copilot").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("GitHub Copilot"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));

        verify(service).findAll("copilot", TaskStatus.PENDING);
    }

    @Test
    void shouldListTasksUsingTitleFilterAlone() throws Exception {
        when(service.findAll("copilot", null)).thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/tasks").param("title", "copilot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(service).findAll("copilot", null);
    }

    @Test
    void shouldListTasksUsingStatusFilterAlone() throws Exception {
        when(service.findAll(null, TaskStatus.PENDING)).thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/tasks").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(service).findAll(null, TaskStatus.PENDING);
    }

    @Test
    void shouldTreatEmptyStatusAsNoFilter() throws Exception {
        when(service.findAll(null, null)).thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/tasks").param("status", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(service).findAll(null, null);
    }

    @Test
    void shouldReturnApiErrorWhenStatusIsUnknown() throws Exception {
        mockMvc.perform(get("/api/tasks").param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Parâmetro inválido"))
                .andExpect(jsonPath("$.errors.status").value("Valor inválido"));

        verifyNoInteractions(service);
    }

    @Test
    void shouldCreateTaskWithPriorityAndReturn201() throws Exception {
        when(service.create(any(TaskRequest.class)))
                .thenReturn(new TaskResponse(1L, "Estudar Spring", "API", TaskStatus.PENDING, TaskPriority.HIGH));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Estudar Spring","description":"API","status":"PENDING","priority":"HIGH"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tasks/1"))
                .andExpect(jsonPath("$.priority").value("HIGH"));

        verify(service).create(any(TaskRequest.class));
    }

    @Test
    void shouldUpdateTaskWithPriorityAndReturn200() throws Exception {
        when(service.update(eq(1L), any(TaskRequest.class)))
                .thenReturn(new TaskResponse(1L, "Estudar Spring", "API", TaskStatus.IN_PROGRESS, TaskPriority.MEDIUM));

        mockMvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Estudar Spring","description":"API","status":"IN_PROGRESS","priority":"MEDIUM"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.priority").value("MEDIUM"));

        verify(service).update(eq(1L), any(TaskRequest.class));
    }

    @Test
    void shouldRejectPostWhenPriorityIsMissing() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Estudar Spring","description":"API","status":"PENDING"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.priority").exists());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectPutWhenPriorityIsMissing() throws Exception {
        mockMvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Estudar Spring","description":"API","status":"PENDING"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.priority").exists());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectPostWhenPriorityIsInvalidWithoutExposingDetails() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Estudar Spring","description":"API","status":"PENDING","priority":"URGENT"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("JSON inválido ou contém valor não permitido"))
                .andExpect(jsonPath("$.errors").isEmpty());

        verifyNoInteractions(service);
    }

    @Test
    void shouldRejectPutWhenPriorityIsInvalidWithoutExposingDetails() throws Exception {
        mockMvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Estudar Spring","description":"API","status":"PENDING","priority":"URGENT"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("JSON inválido ou contém valor não permitido"))
                .andExpect(jsonPath("$.errors").isEmpty());

        verifyNoInteractions(service);
    }
}
