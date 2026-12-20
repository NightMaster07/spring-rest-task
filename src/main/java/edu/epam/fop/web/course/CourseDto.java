package edu.epam.fop.web.course;

public record CourseDto(Long id, String title, String description, int credits) {
    static CourseDto from(Course c) {
        return new CourseDto(c.getId(), c.getTitle(), c.getDescription(), c.getCredits());
    }
}
