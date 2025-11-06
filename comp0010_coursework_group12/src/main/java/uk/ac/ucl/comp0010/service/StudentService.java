package uk.ac.ucl.comp0010.service;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.ucl.comp0010.exception.StudentNotFoundException;
import uk.ac.ucl.comp0010.exception.UsernameAlreadyExistsException;
import uk.ac.ucl.comp0010.model.Student;
import uk.ac.ucl.comp0010.repository.StudentRepository;

/**
 * Student Service: Add Student and getStudentById and getAllStudents.
 *
 * @author Tianyi
 */
@Service
public class StudentService {
  @Autowired
  private StudentRepository studentRepository;

  /**
   * Add student.
   *
   * @param firstName firstname of Student
   * @param lastName  lastname of Student
   * @param userName  username of Student(unique)
   * @param email     email of Student
   * @return Student Entity saved
   * @throws UsernameAlreadyExistsException if username already exists
   */
  @Transactional
  public Student addStudent(String firstName, String lastName, String userName, String email) {
    Optional<Student> existingStudent = studentRepository.findByUserName(userName);
    if (existingStudent.isPresent()) {
      throw new UsernameAlreadyExistsException("Username already exists:" + userName);
    }

    Student savedStudent = new Student(firstName, lastName, userName, email);
    return studentRepository.save(savedStudent);
  }

  /**
   * get a student by id.
   *
   * @param id id of Student
   * @return Student Entity Found
   * @throws StudentNotFoundException if student not exists
   */
  @Transactional(readOnly = true)
  public Student getStudentById(Long id) {
    return studentRepository.findById(id)
        .orElseThrow(() -> new StudentNotFoundException("Student Not Found with Id:" + id));
  }

  /**
   * get all students.
   *
   * @return a list of all students
   */
  @Transactional(readOnly = true)
  public List<Student> getAllStudents() {
    return studentRepository.findAll();
  }


}
