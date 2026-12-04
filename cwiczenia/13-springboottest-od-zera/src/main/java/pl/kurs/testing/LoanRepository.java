package pl.kurs.testing;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    List<Loan> findByReaderAndActiveTrueOrderById(String reader);

    long countByReaderAndActiveTrue(String reader);
}
