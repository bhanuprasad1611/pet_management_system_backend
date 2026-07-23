package com.petcare.app.config;

import com.petcare.app.entity.*;
import com.petcare.app.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PetRepository petRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PetServiceRepository petServiceRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           PetRepository petRepository,
                           AppointmentRepository appointmentRepository,
                           MedicalRecordRepository medicalRecordRepository,
                           PetServiceRepository petServiceRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.petRepository = petRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.petServiceRepository = petServiceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            return; // Data already exists
        }

        // 1. Seed Users
        User admin = new User(null, "Dr. Sarah Jenkins (Admin)", "admin@petcare.com", passwordEncoder.encode("admin123"), "+1 555-0100", Role.ROLE_ADMIN);
        User vet = new User(null, "Dr. Marcus Vance (Veterinarian)", "vet@petcare.com", passwordEncoder.encode("vet123"), "+1 555-0199", Role.ROLE_VET);
        User owner1 = new User(null, "Emily Parker", "owner@petcare.com", passwordEncoder.encode("owner123"), "+1 555-0144", Role.ROLE_OWNER);
        User owner2 = new User(null, "Alex Rivera", "alex@petcare.com", passwordEncoder.encode("owner123"), "+1 555-0188", Role.ROLE_OWNER);

        admin = userRepository.save(admin);
        vet = userRepository.save(vet);
        owner1 = userRepository.save(owner1);
        owner2 = userRepository.save(owner2);

        // 2. Seed Services
        PetServiceEntity service1 = petServiceRepository.save(new PetServiceEntity("Comprehensive Health Examination", "Clinical", "Full physical evaluation, vital signs check, and wellness assessment.", 49.99, 45, true));
        PetServiceEntity service2 = petServiceRepository.save(new PetServiceEntity("Annual Rabies & Core Vaccination", "Preventative", "Core protective vaccines against rabies, distemper, and parvovirus.", 35.00, 20, true));
        PetServiceEntity service3 = petServiceRepository.save(new PetServiceEntity("Full Deluxe Grooming & Bath", "Grooming", "Hydro-surge bath, nail trim, ear cleaning, and custom styling.", 65.00, 60, true));
        PetServiceEntity service4 = petServiceRepository.save(new PetServiceEntity("Dental Scaling & Polishing", "Dental", "Ultrasonic tartar removal and protective enamel polishing under anesthesia.", 150.00, 90, true));

        // 3. Seed Pets
        Pet pet1 = new Pet();
        pet1.setName("Luna");
        pet1.setSpecies("Dog");
        pet1.setBreed("Golden Retriever");
        pet1.setAge(3);
        pet1.setGender("Female");
        pet1.setWeight(28.5);
        pet1.setMicrochipId("985141002341902");
        pet1.setPhotoUrl("https://images.unsplash.com/photo-1552053831-71594a27632d?auto=format&fit=crop&w=600&q=80");
        pet1.setNotes("Friendly, allergic to peanut butter. Up to date on tick medication.");
        pet1.setOwner(owner1);
        pet1 = petRepository.save(pet1);

        Pet pet2 = new Pet();
        pet2.setName("Milo");
        pet2.setSpecies("Cat");
        pet2.setBreed("British Shorthair");
        pet2.setAge(2);
        pet2.setGender("Male");
        pet2.setWeight(4.8);
        pet2.setMicrochipId("985141009823114");
        pet2.setPhotoUrl("https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?auto=format&fit=crop&w=600&q=80");
        pet2.setNotes("Indoor cat. Slightly anxious during vet visits.");
        pet2.setOwner(owner1);
        pet2 = petRepository.save(pet2);

        Pet pet3 = new Pet();
        pet3.setName("Rocky");
        pet3.setSpecies("Dog");
        pet3.setBreed("French Bulldog");
        pet3.setAge(4);
        pet3.setGender("Male");
        pet3.setWeight(12.3);
        pet3.setMicrochipId("985141007712390");
        pet3.setPhotoUrl("https://images.unsplash.com/photo-1583511655857-d19b40a7a54e?auto=format&fit=crop&w=600&q=80");
        pet3.setNotes("Requires regular ear cleaning. Sensitive stomach.");
        pet3.setOwner(owner2);
        pet3 = petRepository.save(pet3);

        // 4. Seed Appointments
        Appointment appt1 = new Appointment();
        appt1.setPet(pet1);
        appt1.setOwner(owner1);
        appt1.setVet(vet);
        appt1.setServiceName("Comprehensive Health Examination");
        appt1.setAppointmentDate(LocalDateTime.now().plusDays(2).withHour(10).withMinute(0));
        appt1.setStatus(Appointment.Status.CONFIRMED);
        appt1.setReason("Annual wellness physical checkup");
        appointmentRepository.save(appt1);

        Appointment appt2 = new Appointment();
        appt2.setPet(pet2);
        appt2.setOwner(owner1);
        appt2.setVet(vet);
        appt2.setServiceName("Annual Rabies & Core Vaccination");
        appt2.setAppointmentDate(LocalDateTime.now().plusDays(5).withHour(14).withMinute(30));
        appt2.setStatus(Appointment.Status.PENDING);
        appt2.setReason("Boosters due this month");
        appointmentRepository.save(appt2);

        // 5. Seed Medical Records
        MedicalRecord med1 = new MedicalRecord();
        med1.setPet(pet1);
        med1.setVet(vet);
        med1.setVisitDate(LocalDate.now().minusMonths(3));
        med1.setDiagnosis("Mild Otitis Externa (Ear Inflammation)");
        med1.setTreatment("Administered Otomax topical drops 2x daily for 7 days.");
        med1.setVaccineName("DHPP Booster");
        med1.setNextDueDate(LocalDate.now().plusMonths(9));
        med1.setNotes("Patient responded well. Ears clean upon follow-up inspection.");
        medicalRecordRepository.save(med1);

        System.out.println(">>> Demo data seeded successfully! Login Credentials:");
        System.out.println("Admin: admin@petcare.com / admin123");
        System.out.println("Vet: vet@petcare.com / vet123");
        System.out.println("Owner: owner@petcare.com / owner123");
    }
}
