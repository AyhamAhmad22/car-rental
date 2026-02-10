package com.carrental.repository;

import com.carrental.entity.Favorite;
import com.carrental.entity.User;
import com.carrental.entity.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUser(User user);
    Optional<Favorite> findByUserAndCar(User user, Car car);
    boolean existsByUserAndCar(User user, Car car);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM Favorite f WHERE f.user = :user AND f.car = :car")
    void deleteByUserAndCar(@Param("user") User user, @Param("car") Car car);
}
