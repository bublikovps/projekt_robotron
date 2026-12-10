package com.robotron.server.service;

import com.robotron.server.dto.contract.EmploymentContractCreateRequest;
import com.robotron.server.dto.contract.EmploymentContractResponse;
import com.robotron.server.dto.contract.EmploymentContractUpdateRequest;
import com.robotron.server.exception.BusinessException;
import com.robotron.server.exception.NotFoundException;
import com.robotron.server.mapper.EmploymentContractMapper;
import com.robotron.server.model.Employee;
import com.robotron.server.model.EmploymentContract;
import com.robotron.server.repository.EmployeeRepository;
import com.robotron.server.repository.EmploymentContractRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class EmploymentContractService {

    private static final Pattern CONTRACT_NUMBER_PATTERN = Pattern.compile("^CTR-(\\d+)$", Pattern.CASE_INSENSITIVE);

    private final EmploymentContractRepository contractRepository;
    private final EmployeeRepository employeeRepository;

    public EmploymentContractService(
            EmploymentContractRepository contractRepository,
            EmployeeRepository employeeRepository
    ) {
        this.contractRepository = contractRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<EmploymentContractResponse> getAllContracts() {
        return contractRepository.findByActiveTrue()
                .stream()
                .map(EmploymentContractMapper::toResponse)
                .toList();
    }

    public List<EmploymentContractResponse> getArchivedContracts() {
        return contractRepository.findByActiveFalse()
                .stream()
                .map(EmploymentContractMapper::toResponse)
                .toList();
    }

    public List<EmploymentContractResponse> getAllContractsIncludingArchived() {
        return contractRepository.findAll()
                .stream()
                .map(EmploymentContractMapper::toResponse)
                .toList();
    }

    public EmploymentContractResponse createContract(EmploymentContractCreateRequest request) {
        String resolvedContractNumber = (request.getContractNumber() == null || request.getContractNumber().isBlank())
                ? generateNextContractNumber()
                : request.getContractNumber().trim();

        if (contractRepository.existsByContractNumberIgnoreCase(resolvedContractNumber)) {
            throw new BusinessException("Vertragsnummer existiert bereits!");
        }

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new NotFoundException("Mitarbeiter nicht gefunden!"));

        if (contractRepository.findByEmployeeIdAndActiveTrue(employee.getId()).isPresent()) {
            throw new BusinessException("Für diesen Mitarbeiter existiert bereits ein aktiver Vertrag!");
        }

        EmploymentContract contract = new EmploymentContract();
        contract.setEmployee(employee);
        contract.setContractNumber(resolvedContractNumber);
        contract.setContractType(request.getContractType());
        contract.setStartDate(request.getStartDate());
        contract.setEndDate(request.getEndDate());
        contract.setWeeklyHours(request.getWeeklyHours());
        contract.setSalary(request.getSalary());
        contract.setActive(true);

        EmploymentContract saved = contractRepository.save(contract);
        return EmploymentContractMapper.toResponse(saved);
    }

    private String generateNextContractNumber() {
        int maxNumber = 0;
        for (EmploymentContract existing : contractRepository.findAll()) {
            String num = existing.getContractNumber();
            if (num != null) {
                Matcher matcher = CONTRACT_NUMBER_PATTERN.matcher(num.trim());
                if (matcher.matches()) {
                    int parsed = Integer.parseInt(matcher.group(1));
                    if (parsed > maxNumber) {
                        maxNumber = parsed;
                    }
                }
            }
        }
        String candidate;
        do {
            maxNumber++;
            candidate = String.format("CTR-%03d", maxNumber);
        } while (contractRepository.existsByContractNumberIgnoreCase(candidate));

        return candidate;
    }

    public EmploymentContractResponse updateContract(Long id, EmploymentContractUpdateRequest request) {
        EmploymentContract contract = contractRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Vertrag nicht gefunden!"));

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new NotFoundException("Mitarbeiter nicht gefunden!"));

        contract.setEmployee(employee);
        contract.setContractNumber(request.getContractNumber().trim());
        contract.setContractType(request.getContractType());
        contract.setStartDate(request.getStartDate());
        contract.setEndDate(request.getEndDate());
        contract.setWeeklyHours(request.getWeeklyHours());
        contract.setSalary(request.getSalary());

        EmploymentContract updated = contractRepository.save(contract);
        return EmploymentContractMapper.toResponse(updated);
    }

    public void archiveContract(Long id) {
        EmploymentContract contract = contractRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Vertrag nicht gefunden!"));

        contract.setActive(false);
        contractRepository.save(contract);
    }

    public void restoreContract(Long id) {
        EmploymentContract contract = contractRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Vertrag nicht gefunden!"));

        if (contract.getEmployee() != null
                && contractRepository.findByEmployeeIdAndActiveTrue(contract.getEmployee().getId()).isPresent()) {
            throw new BusinessException("Wiederherstellung nicht möglich. Es existiert bereits ein aktiver Vertrag für diesen Mitarbeiter.");
        }

        contract.setActive(true);
        contractRepository.save(contract);
    }

    public void permanentlyDeleteContract(Long id) {
        EmploymentContract contract = contractRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Vertrag nicht gefunden!"));

        contractRepository.delete(contract);
    }
}
