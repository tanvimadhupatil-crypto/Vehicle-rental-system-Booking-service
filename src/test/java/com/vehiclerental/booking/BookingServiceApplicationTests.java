package com.vehiclerental.booking;
 
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.mockito.MockedStatic;
 
import static org.mockito.Mockito.mockStatic;
 
class BookingServiceApplicationTest {
 
    @Test
    void testMainMethod() {
 
        String[] args = {};
 
        try (MockedStatic<SpringApplication> mockedSpring =
                     mockStatic(SpringApplication.class)) {
 
            BookingServiceApplication.main(args);
 
            mockedSpring.verify(() ->
                    SpringApplication.run(
                            BookingServiceApplication.class, args
                    )
            );
        }
    }
}