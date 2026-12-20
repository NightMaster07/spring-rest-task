package edu.epam.fop.web.student;

import edu.epam.fop.web.common.NotFoundException;
import edu.epam.fop.web.common.PageResponse;
import edu.epam.fop.web.common.UnprocessableEntityException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository repository;

    @Transactional(readOnly = true)
    public PageResponse<StudentDto> findAll(int page, int size) {
        var result = repository.findAll(PageRequest.of(page, size, Sort.by("id")));
        return new PageResponse<>(result.getContent().stream().map(StudentDto::from).toList(), size, page);
    }

    @Transactional(readOnly = true)
    public StudentDto findById(Long id) {
        return StudentDto.from(getOrThrow(id));
    }

    @Transactional
    public StudentDto create(StudentCreateRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new UnprocessableEntityException("Student with email " + request.email() + " already exists");
        }
        Student student = new Student();
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setEmail(request.email());
        student.setBirthDate(request.birthDate());
        return StudentDto.from(repository.saveAndFlush(student));
    }

    @Transactional
    public StudentDto update(Long id, StudentUpdateRequest request) {
        Student student = getOrThrow(id);
        if (repository.existsByEmailAndIdNot(request.email(), id)) {
            throw new UnprocessableEntityException("Student with email " + request.email() + " already exists");
        }
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setEmail(request.email());
        student.setBirthDate(request.birthDate());
        return StudentDto.from(repository.saveAndFlush(student));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Student getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student with id " + id + " not found"));
    }
}
