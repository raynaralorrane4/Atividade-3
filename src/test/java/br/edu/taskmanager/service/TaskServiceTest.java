package br.edu.taskmanager.service;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;
import br.edu.taskmanager.dto.TaskRequest; import br.edu.taskmanager.entity.*; import br.edu.taskmanager.exception.TaskNotFoundException; import br.edu.taskmanager.repository.TaskRepository;
import java.util.List; import java.util.Optional; import org.junit.jupiter.api.*; import org.mockito.*;
class TaskServiceTest {
 @Mock TaskRepository repository; @InjectMocks TaskService service;
 @BeforeEach void setup(){MockitoAnnotations.openMocks(this);}
 @Test void shouldSearchByTitleAfterTrimming(){Task task=new Task("Copilot básico",null,TaskStatus.PENDING,TaskPriority.LOW);when(repository.findByTitleContainingIgnoreCase("Copilot")).thenReturn(List.of(task));var result=service.findAll("  Copilot  ",null);assertEquals(1,result.size());verify(repository).findByTitleContainingIgnoreCase("Copilot");}
 @Test void shouldTreatMissingEmptyAndWhitespaceTitleAsNoFilter(){service.findAll(null,null);service.findAll("",null);service.findAll("   ",null);verify(repository,times(3)).findAll();}
 @Test void shouldFilterByStatusWhenTitleIsMissingOrBlank(){service.findAll(null,TaskStatus.PENDING);service.findAll(" ",TaskStatus.PENDING);verify(repository,times(2)).findByStatus(TaskStatus.PENDING);}
 @Test void shouldFilterByTitleAndStatusTogether(){service.findAll("copilot",TaskStatus.PENDING);verify(repository).findByTitleContainingIgnoreCaseAndStatus("copilot",TaskStatus.PENDING);}
 @Test void shouldCreateTaskWhenInputIsValid(){Task task=new Task("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.HIGH);when(repository.save(any(Task.class))).thenReturn(task);var result=service.create(new TaskRequest("Estudar Copilot","Laboratório",TaskStatus.PENDING,TaskPriority.HIGH));assertEquals("Estudar Copilot",result.title());assertEquals(TaskPriority.HIGH,result.priority());verify(repository).save(argThat(saved->saved.getPriority()==TaskPriority.HIGH));}
 @Test void shouldThrowWhenTaskDoesNotExist(){when(repository.findById(99L)).thenReturn(Optional.empty());assertThrows(TaskNotFoundException.class,()->service.findById(99L));}
 @Test void shouldDeleteExistingTask(){Task task=new Task("Tarefa válida","Descrição",TaskStatus.PENDING,TaskPriority.MEDIUM);when(repository.findById(1L)).thenReturn(Optional.of(task));service.delete(1L);verify(repository).delete(task);}
 @Test void shouldUpdateExistingTask(){Task task=new Task("Título antigo","Descrição",TaskStatus.PENDING,TaskPriority.LOW);when(repository.findById(1L)).thenReturn(Optional.of(task));var result=service.update(1L,new TaskRequest("Título novo","Nova descrição",TaskStatus.DONE,TaskPriority.HIGH));assertEquals(TaskStatus.DONE,result.status());assertEquals(TaskPriority.HIGH,result.priority());assertEquals("Título novo",result.title());}
}
