package com.petcare.app.repository;

import com.petcare.app.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByOwnerIdOrderByAppointmentDateDesc(Long ownerId);

    List<Appointment> findByVetIdOrderByAppointmentDateDesc(Long vetId);

    List<Appointment> findByPetId(Long petId);
}
