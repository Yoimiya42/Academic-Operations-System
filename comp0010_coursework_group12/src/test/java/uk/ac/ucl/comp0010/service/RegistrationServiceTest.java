package uk.ac.ucl.comp0010.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.ac.ucl.comp0010.exception.ResourceAlreadyExistsException;
import uk.ac.ucl.comp0010.exception.ResourceNotFoundException;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.repository.RegistrationRepository;
import uk.ac.ucl.comp0010.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @Mock
    private RegistrationRepository registrationRepository;

    @InjectMocks
    private RegistrationService registrationService;

    // ========= addRegistration =========
    @Test
    void addRegistration_existingRegistrationDoesNotMatch_skipsAndRegisters() {
        String userName = "alice";
        String moduleCode = "COMP0010";        // the module we're trying to add
        String otherModuleCode = "COMP9999";   // module already present on the student

        // real objects
        Student student = new Student("Alice", "Example", userName, "alice@ucl.ac.uk");
        Module existingModule = new Module("Other Module", otherModuleCode, true);
        Module newModule = new Module("Software Engineering", moduleCode, true);

        // student already registered on a DIFFERENT module (so sameModule will be false)
        student.registerModule(existingModule, LocalDate.now(), "A");

        when(studentRepository.findByUserName(userName)).thenReturn(Optional.of(student));
        when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.of(newModule));

        // call should proceed normally and add the new registration (no exception)
        registrationService.addRegistration(userName, moduleCode);

        // verification: after addRegistration student should have a registration for moduleCode
        boolean containsNewModule = student.getRegistrations().stream()
            .anyMatch(r -> r.getModule().getCode().equals(moduleCode));
        assertTrue(containsNewModule, "student should now be registered on " + moduleCode);
    }


    @Test
    void addRegistration_alreadyExists_throws_withRealObjects() {
        String userName = "alice";
        String moduleCode = "COMP0010";

        // real domain objects (not mocks)
        Student student = new Student("Alice", "Example", userName, "alice@ucl.ac.uk");
        Module module = new Module("Software Engineering", moduleCode, true);

        // create a real registration by using the public API
        student.registerModule(module, LocalDate.now(), "A");

        when(studentRepository.findByUserName(userName)).thenReturn(Optional.of(student));
        when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.of(module));

        // should find existing registration and throw
        assertThrows(ResourceAlreadyExistsException.class,
            () -> registrationService.addRegistration(userName, moduleCode));
    }

    @Test
    void addRegistration_success() {
        String userName = "alice";
        String moduleCode = "COMP0010";

        Student student = org.mockito.Mockito.mock(Student.class);
        Module module = org.mockito.Mockito.mock(Module.class);

        // can find both student and registration
        when(studentRepository.findByUserName(userName)).thenReturn(Optional.of(student));
        when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.of(module));
        // no registration
        when(student.getRegistrations()).thenReturn(new HashSet<>());

        registrationService.addRegistration(userName, moduleCode);

        // calling student.registerModule(...)
        verify(student).registerModule(eq(module), any(LocalDate.class), eq("A"));
    }

    @Test
    void addRegistration_studentNotFound_throws() {
        String userName = "alice";
        String moduleCode = "COMP0010";

        // cant find student
        when(studentRepository.findByUserName(userName)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> registrationService.addRegistration(userName, moduleCode));

        // shouldn't check module in this case
        verify(moduleRepository, never()).findByCode(moduleCode);
    }

    @Test
    void addRegistration_moduleNotFound_throws() {
        String userName = "alice";
        String moduleCode = "COMP0010";

        Student student = org.mockito.Mockito.mock(Student.class);

        when(studentRepository.findByUserName(userName)).thenReturn(Optional.of(student));
        // no module found
        when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> registrationService.addRegistration(userName, moduleCode));
    }

    @Test
    void addRegistration_alreadyExists_throws() {
        String userName = "alice";
        String moduleCode = "COMP0010";

        Student student = org.mockito.Mockito.mock(Student.class);
        Module module = org.mockito.Mockito.mock(Module.class);
        Registration existingRegistration = org.mockito.Mockito.mock(Registration.class);

        when(studentRepository.findByUserName(userName)).thenReturn(Optional.of(student));
        when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.of(module));

        when(existingRegistration.getStudent()).thenReturn(student);
        when(existingRegistration.getModule()).thenReturn(module);
        when(student.getUserName()).thenReturn(userName);

        when(module.getCode()).thenReturn(moduleCode);
        when(module.getName()).thenReturn("Software Engineering");

        Set<Registration> registrations = new HashSet<>();
        registrations.add(existingRegistration);
        when(student.getRegistrations()).thenReturn(registrations);

        assertThrows(ResourceAlreadyExistsException.class,
                () -> registrationService.addRegistration(userName, moduleCode));

        // shouldn't call registerModule
        verify(student, never()).registerModule(any(Module.class), any(LocalDate.class), any());
    }


    // ========= deleteRegistration =========

    @Test
    void deleteRegistration_registrationNotFound_afterLoop_throws() {
        String userName = "bob";
        String moduleCode = "COMP0011";        // code we WILL NOT match
        String otherModuleCode = "COMP9999";   // code present in student's regs

        Student student = new Student("Bob", "Example", userName, "bob@ucl.ac.uk");
        Module otherModule = new Module("Other", otherModuleCode, true);

        // create registration using public API
        student.registerModule(otherModule, LocalDate.now(), "A");
        // student.getRegistrations() now contains a registration for COMP9999

        when(studentRepository.findByUserName(userName)).thenReturn(Optional.of(student));
        when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.of(new Module("Math", moduleCode, true)));

        // This should go through the for-loop and then throw the final ResourceNotFoundException
        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
            () -> registrationService.deleteRegistration(userName, moduleCode));
        // optional: check message contains moduleCode
        assertTrue(ex.getMessage().contains(moduleCode));
    }

    @Test
    void deleteRegistration_success() {
        String userName = "bobb";
        String moduleCode = "COMP0011";

        Student student = new Student("bob","dylan",userName,"bob@ucl.ac.uk");
        Module module = new Module("Math",moduleCode,true);
        student.registerModule(module,LocalDate.now(),"A");

        when(studentRepository.findByUserName(userName)).thenReturn(Optional.of(student));
        when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.of(module));

        registrationService.deleteRegistration(userName, moduleCode);
    }

    @Test
    void deleteRegistration_registrationNotFound_throws() {
        String userName = "bob";
        String moduleCode = "COMP0011";

        Student student = org.mockito.Mockito.mock(Student.class);
        Module module = org.mockito.Mockito.mock(Module.class);

        when(studentRepository.findByUserName(userName)).thenReturn(Optional.of(student));
        when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.of(module));

        // empty set，contains must be false
        when(student.getRegistrations()).thenReturn(new HashSet<>());

        assertThrows(ResourceNotFoundException.class,
                () -> registrationService.deleteRegistration(userName, moduleCode));

        // not found, cannot call removeRegistration
        verify(student, never()).removeRegistration(any(Registration.class));
    }

    @Test
    void deleteRegistration_studentNotFound_throws() {
        String userName = "bob";
        String moduleCode = "COMP0011";

        // cannot find student
        when(studentRepository.findByUserName(userName)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> registrationService.deleteRegistration(userName, moduleCode));

        // shouldn't check module
        verify(moduleRepository, never()).findByCode(moduleCode);
    }

    @Test
    void deleteRegistration_moduleNotFound_throws() {
        String userName = "bob";
        String moduleCode = "COMP0011";

        Student student = org.mockito.Mockito.mock(Student.class);

        when(studentRepository.findByUserName(userName)).thenReturn(Optional.of(student));
        // cannot find module
        when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> registrationService.deleteRegistration(userName, moduleCode));
    }

    // ========= getStudentRegistrations =========

    @Test
    void getStudentRegistrations_success() {
        String userName = "charlie";
        Long studentId = 1L;

        Student student = org.mockito.Mockito.mock(Student.class);
        Set<Registration> regs = new HashSet<>();
        regs.add(org.mockito.Mockito.mock(Registration.class));

        when(studentRepository.findByUserName(userName)).thenReturn(Optional.of(student));
        when(student.getId()).thenReturn(studentId);
        when(registrationRepository.findAllByStudentId(studentId)).thenReturn(new ArrayList<>(regs)); //over stubbing I think...

        Set<Registration> result = registrationService.getStudentRegistrations(userName);

        assertEquals(regs, result);
        assertEquals(1, result.size());
    }

    @Test
    void getStudentRegistrations_studentNotFound_throws() {
        String userName = "charlie";

        when(studentRepository.findByUserName(userName)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> registrationService.getStudentRegistrations(userName));
    }

    // ========= getModuleRegistrations =========

    @Test
    void getModuleRegistrations_success() {
        String moduleCode = "COMP0012";

        Module module = org.mockito.Mockito.mock(Module.class);
        Set<Registration> regs = new HashSet<>();
        regs.add(org.mockito.Mockito.mock(Registration.class));

        when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.of(module));
        when(registrationRepository.findAllByModuleCode(moduleCode)).thenReturn(new ArrayList<>(regs));

        Set<Registration> result = registrationService.getModuleRegistrations(moduleCode);

        assertEquals(regs, result);
        assertEquals(1, result.size());
    }

    @Test
    void getModuleRegistrations_moduleNotFound_throws() {
        String moduleCode = "COMP0012";

        when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> registrationService.getModuleRegistrations(moduleCode));
    }
}
