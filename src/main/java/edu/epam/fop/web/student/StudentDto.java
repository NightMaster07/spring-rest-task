package edu.epam.fop.web.student;

import java.time.LocalDate;

public record StudentDto(Long id, String firstName, String lastName, String email, LocalDate birthDate) {
    static StudentDto from(Student s) {
        return new StudentDto(s.getId(), s.getFirstName(), s.getLastName(), s.getEmail(), s.getBirthDate());
    }
}
