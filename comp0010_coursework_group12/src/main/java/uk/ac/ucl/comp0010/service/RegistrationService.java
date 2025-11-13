package uk.ac.ucl.comp0010.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.ucl.comp0010.exception.UsernameAlreadyExistsException;
import uk.ac.ucl.comp0010.exception.ModuleNotFoundException;
import uk.ac.ucl.comp0010.exception.StudentNotFoundException;
import uk.ac.ucl.comp0010.exception.RegistrationAlreadyExistsException;
import uk.ac.ucl.comp0010.exception.RegistrationNotFoundException;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.model.Module;
import uk.ac.ucl.comp0010.model.Registration;
import uk.ac.ucl.comp0010.repository.StudentRepository;
import uk.ac.ucl.comp0010.repository.ModuleRepository;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
/**
 * Registration Service:
 * -Add a registration for a student on a module: addRegistration
 * -Unregister a student on a module: deleteRegistration
 * -Check a student's all registrations: List<Registration> getStudentRegistration(String userName)
 * -Check a module's all registered students: List<Registration> getModuleRegistration(String moduleCode)
 *
 *
 * @author Waiwai
 */

@Service
public class RegistrationService {
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private ModuleRepository moduleRepository;

    /**
     * add a registration for a student on an module by userName and moduleCode
     * @param userName
     * @param moduleCode
     *
     */
    @Transactional
    public void addRegistration(String userName, String moduleCode) {
        Student student = studentRepository.findByUserName(userName)
                .orElseThrow(() -> new StudentNotFoundException("Student Not Found with UserName: " + userName));
        Module module = moduleRepository.findByCode(moduleCode)
                .orElseThrow(() -> new ModuleNotFoundException("Module Not Found with ModuleCode: " + moduleCode));
        for (Registration existingRegistration : student.getRegistrations()) {
            if (existingRegistration.getModule().getCode().equals(moduleCode) && existingRegistration.getStudent().getUserName().equals(userName)) {
                throw new RegistrationAlreadyExistsException("Registration for " + userName + " on module " + module.getName() + " already exists");
            }
        }
        student.registerModule(module, LocalDate.now(),"A");
    }

    /**
     * delete a registration by a student's username and moduleCode
     * @param userName
     * @param moduleCode
     */
    @Transactional
    public void deleteRegistration(String userName, String moduleCode) {
        Student student = studentRepository.findByUserName(userName)
                .orElseThrow(() -> new StudentNotFoundException("Student Not Found with UserName: " + userName));
        Module module = moduleRepository.findByCode(moduleCode)
                .orElseThrow(() -> new ModuleNotFoundException("Module Not Found with ModuleCode: " + moduleCode));
        Registration currentRegistration = new Registration(module,LocalDate.now(),"A");
        if (!student.getRegistrations().contains(currentRegistration)) {
            throw new RegistrationNotFoundException("Registration not found for " + userName + " on modulecode " + moduleCode);
        }
        student.removeRegistration(currentRegistration);
    }

    @Transactional
    public Set<Registration> getStudentRegistrations(String userName) {
        Student student = studentRepository.findByUserName(userName)
                .orElseThrow(() -> new StudentNotFoundException("Student Not Found with UserName: " + userName));
        return student.getRegistrations();
    }

    @Transactional
    public Set<Registration> getModuleRegistrations(String moduleCode) {
        Module module = moduleRepository.findByCode(moduleCode)
                .orElseThrow(() -> new ModuleNotFoundException("Module Not Found with ModuleCode: " + moduleCode));
        return module.getRegistrations();
    }
}