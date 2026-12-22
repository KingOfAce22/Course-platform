
package com.courseplatform.course_platform_backend.service;

import com.courseplatform.course_platform_backend.dto.ContactRequest;
import com.courseplatform.course_platform_backend.entity.ContactMessage;
import com.courseplatform.course_platform_backend.repository.ContactRepository;
import org.springframework.stereotype.Service;

@Service
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public void submitEnquiry(ContactRequest request) {

        ContactMessage contact = new ContactMessage();

        contact.setName(request.name().trim());
        contact.setEmail(request.email().trim().toLowerCase());
        contact.setSubject(request.subject().trim());
        contact.setMessage(request.message().trim());

        contactRepository.save(contact);
    }
}
