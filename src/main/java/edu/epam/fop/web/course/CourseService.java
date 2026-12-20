package edu.epam.fop.web.course;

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
public class CourseService {

    private final CourseRepository repository;

    @Transactional(readOnly = true)
    public PageResponse<CourseDto> findAll(int page, int size) {
        var result = repository.findAll(PageRequest.of(page, size, Sort.by("id")));
        return new PageResponse<>(result.getContent().stream().map(CourseDto::from).toList(), size, page);
    }

    @Transactional(readOnly = true)
    public CourseDto findById(Long id) {
        return CourseDto.from(getOrThrow(id));
    }

    @Transactional
    public CourseDto create(CourseCreateRequest request) {
        if (repository.existsByTitle(request.title())) {
            throw new UnprocessableEntityException("Course with title '" + request.title() + "' already exists");
        }
        Course course = new Course();
        course.setTitle(request.title());
        course.setDescription(request.description());
        course.setCredits(request.credits());
        return CourseDto.from(repository.saveAndFlush(course));
    }

    @Transactional
    public CourseDto update(Long id, CourseUpdateRequest request) {
        Course course = getOrThrow(id);
        if (repository.existsByTitleAndIdNot(request.title(), id)) {
            throw new UnprocessableEntityException("Course with title '" + request.title() + "' already exists");
        }
        course.setTitle(request.title());
        course.setDescription(request.description());
        course.setCredits(request.credits());
        return CourseDto.from(repository.saveAndFlush(course));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Course getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Course with id " + id + " not found"));
    }
}
