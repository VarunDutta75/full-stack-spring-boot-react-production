package com.medinar.fullstackspringbootreact.student;

import com.medinar.fullstackspringbootreact.student.exception.BadRequestException;
import com.medinar.fullstackspringbootreact.student.exception.NotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class StudentService {
    private final StudentRepository studentRepository;

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Cacheable(cacheNames = "students", key = "#studentId")
    public Student getStudentById(Long studentId) {
        return studentRepository.findById(studentId).orElseThrow(() ->
                new NotFoundException(String.format(
                        "Student with id %s does not exists",
                        studentId
                ))
        );
    }

    public void addStudent(Student student) throws BadRequestException {
        Boolean emailExists = studentRepository.existsByEmail(student.getEmail());
        if (emailExists) {
            throw new BadRequestException(String.format(
                    "Email `%s` already exist",
                    student.getEmail()
            ));
        }
        studentRepository.save(student);
    }

    @CacheEvict(cacheNames = "students", key = "#studentId")
    public void deleteStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new NotFoundException(String.format(
                    "Student with id %s does not exists",
                    studentId
            ));
        }
        studentRepository.deleteById(studentId);
    }

    @CacheEvict(cacheNames = "students", key = "#student.id")
    public void updateStudent(Student student) {
        studentRepository.save(student);
    }
}
