package com.parcial.dos.parcialdos.account.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.parcial.dos.parcialdos.account.dto.AccountRequestDTO;
import com.parcial.dos.parcialdos.account.dto.AccountResponseDTO;
import com.parcial.dos.parcialdos.account.dto.AccountOwnerBalanceDTO;
import com.parcial.dos.parcialdos.account.entity.Account;
import com.parcial.dos.parcialdos.account.repository.AccountRepository;

@Service
public class AccountService implements IAccountService {

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public AccountResponseDTO create(AccountRequestDTO request) {
        Account account = new Account();
        account.setAccountNumber(request.getNumeroCuenta());
        account.setOwnerName(request.getDueno());
        account.setBalance(request.getBalanceActual() != null ? request.getBalanceActual() : BigDecimal.ZERO);
        account.setActive(true);

        Account savedAccount = repository.save(account);
        return convertToResponseDTO(savedAccount);
    }

    @Override
    public List<AccountResponseDTO> getAll() {
        return repository.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AccountResponseDTO getById(Long id) {
        Optional<Account> account = repository.findById(id);
        if (account.isPresent()) {
            return convertToResponseDTO(account.get());
        }
        return null; // En un proyecto real, lanzarías una excepción personalizada
    }

    @Override
    public String update(Long id, AccountRequestDTO request) {
        Optional<Account> accountOpt = repository.findById(id);
        if (accountOpt.isPresent()) {
            Account account = accountOpt.get();
            BigDecimal balanceAnterior = account.getBalance();
            BigDecimal nuevoBalance = request.getBalanceActual();
            
            account.setBalance(nuevoBalance);
            repository.save(account);
            
            return String.format("La cuenta %s fue actualizada: balanceAnterior=%.2f, balanceActual=%.2f",
                    account.getAccountNumber(), balanceAnterior, nuevoBalance);
        }
        return "Cuenta no encontrada";
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public AccountOwnerBalanceDTO findByNumeroCuenta(String numeroCuenta) {
        Optional<Account> account = repository.findByAccountNumber(numeroCuenta);
        if (account.isPresent()) {
            Account acc = account.get();
            return new AccountOwnerBalanceDTO(acc.getOwnerName(), acc.getBalance());
        }
        return null; // En un proyecto real, lanzarías una excepción personalizada
    }

    private AccountResponseDTO convertToResponseDTO(Account account) {
        return new AccountResponseDTO(
                account.getId(),
                account.getAccountNumber(),
                account.getOwnerName(),
                account.getBalance(),
                account.getActive()
        );
    }
}