package uk.ac.ucl.comp0010.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import uk.ac.ucl.comp0010.exception.ModuleNotFoundException;
import uk.ac.ucl.comp0010.exception.RegistrationAlreadyExistsException;
import uk.ac.ucl.comp0010.exception.RegistrationNotFoundException;
import uk.ac.ucl.comp0010.exception.StudentNotFoundException;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import uk.ac.ucl.comp0010.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @InjectMocks
    private RegistrationService registrationService;

    // ========= addRegistration =========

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

        assertThrows(StudentNotFoundException.class,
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

        assertThrows(ModuleNotFoundException.class,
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

        assertThrows(RegistrationAlreadyExistsException.class,
                () -> registrationService.addRegistration(userName, moduleCode));

        // shouldn't call registerModule
        verify(student, never()).registerModule(any(Module.class), any(LocalDate.class), any());
    }


    // ========= deleteRegistration =========

    @Test
    void deleteRegistration_success() {
        String userName = "bob";
        String moduleCode = "COMP0011";

        Student student = org.mockito.Mockito.mock(Student.class);
        Module module = org.mockito.Mockito.mock(Module.class);

        when(studentRepository.findByUserName(userName)).thenReturn(Optional.of(student));
        when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.of(module));

        // create a Set，rewrite contains，to let any of its returns true，so there won't be RegistrationNotFoundException
        Set<Registration> registrations = new HashSet<Registration>() {
            @Override
            public boolean contains(Object o) {
                return true;
            }
        };

        when(student.getRegistrations()).thenReturn(registrations);

        registrationService.deleteRegistration(userName, moduleCode);

        // should call removeRegistration
        verify(student).removeRegistration(any(Registration.class));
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

        assertThrows(RegistrationNotFoundException.class,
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

        assertThrows(StudentNotFoundException.class,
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

        assertThrows(ModuleNotFoundException.class,
                () -> registrationService.deleteRegistration(userName, moduleCode));
    }

    // ========= getStudentRegistrations =========

    @Test
    void getStudentRegistrations_success() {
        String userName = "charlie";

        Student student = org.mockito.Mockito.mock(Student.class);
        Set<Registration> regs = new HashSet<>();
        regs.add(org.mockito.Mockito.mock(Registration.class));

        when(studentRepository.findByUserName(userName)).thenReturn(Optional.of(student));
        when(student.getRegistrations()).thenReturn(regs);

        Set<Registration> result = registrationService.getStudentRegistrations(userName);

        assertSame(regs, result);
        assertEquals(1, result.size());
    }

    @Test
    void getStudentRegistrations_studentNotFound_throws() {
        String userName = "charlie";

        when(studentRepository.findByUserName(userName)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class,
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
        when(module.getRegistrations()).thenReturn(regs);

        Set<Registration> result = registrationService.getModuleRegistrations(moduleCode);

        assertSame(regs, result);
        assertEquals(1, result.size());
    }

    @Test
    void getModuleRegistrations_moduleNotFound_throws() {
        String moduleCode = "COMP0012";

        when(moduleRepository.findByCode(moduleCode)).thenReturn(Optional.empty());

        assertThrows(ModuleNotFoundException.class,
                () -> registrationService.getModuleRegistrations(moduleCode));
    }
}
