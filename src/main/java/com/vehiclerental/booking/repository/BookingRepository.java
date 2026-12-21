 
package com.vehiclerental.booking.repository;
 
import java.util.List;
 
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
 
import com.vehiclerental.booking.entity.Booking;
 
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
 
    List<Booking> findByUserEmail(String userEmail);
 
}
 