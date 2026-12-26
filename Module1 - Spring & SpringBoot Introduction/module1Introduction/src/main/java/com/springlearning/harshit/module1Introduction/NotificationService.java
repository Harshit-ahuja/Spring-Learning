package com.springlearning.harshit.module1Introduction;

import org.springframework.stereotype.Component;

// @Component can be added on interface but serve no real purpose
@Component
public interface NotificationService {

    // Public and abstract by default. If you want it to have a body, use the keyword 'default' along with the method signature
    void notify(String message);
}
