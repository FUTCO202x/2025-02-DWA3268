package com.parcial.dos.parcialdos.account.impl.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.parcial.dos.parcialdos.account.dto.AccountOwnerBalanceDTO;
import com.parcial.dos.parcialdos.account.dto.AccountRequestDTO;
import com.parcial.dos.parcialdos.account.dto.AccountResponseDTO;
import com.parcial.dos.parcialdos.account.entity.Account;
import com.parcial.dos.parcialdos.account.impl.IAccountService;
import com.parcial.dos.parcialdos.account.repository.AccountRepository;

@Service
@Transactional
public class AccountService implements IAccountService {

    private final AccountRepository repo;

    public AccountService(AccountRepository repo) { this.repo = repo; }

  
    private AccountResponseDTO toResponse(Account a) {
        AccountResponseDTO dto = new AccountResponseDTO();
        dto.setId(a.getId());
        dto.setNumeroCuenta(a.getAccountNumber());
        dto.setDueno(a.getOwnerName());
        dto.setBalanceActual(a.getBalance());
        dto.setActive(a.getActive());
        return dto;
    }

    private Account fromRequest(AccountRequestDTO dto) {
        Account a = new Account();
        a.setAccountNumber(dto.getNumeroCuenta());
        a.setOwnerName(dto.getDueno());
        a.setBalance(dto.getBalanceActual() == null ? BigDecimal.ZERO : dto.getBalanceActual());
        a.setActive(true);
        return a;
    }

    @Override
    public AccountResponseDTO create(AccountRequestDTO request) {
        return toResponse(repo.save(fromRequest(request)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getAll() {
        return repo.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponseDTO getById(Long id) {
        return repo.findById(id).map(this::toResponse).orElse(null);
    }

    @Override
    public String update(Long id, AccountRequestDTO request) {
        return repo.findById(id).map(acc -> {
            BigDecimal anterior = acc.getBalance();
            BigDecimal nuevo = request.getBalanceActual() == null ? anterior : request.getBalanceActual();
            acc.setBalance(nuevo);
            repo.save(acc);
            return String.format("La cuenta %s fue actualizada: balanceAnterior=%s, balanceActual=%s",
                    acc.getAccountNumber(), anterior, nuevo);
        }).orElse("Cuenta no encontrada");
    }

    @Override
    public void delete(Long id) {
        repo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountOwnerBalanceDTO findByNumeroCuenta(String numeroCuenta) {
        return repo.findByAccountNumber(numeroCuenta)
                .map(a -> new AccountOwnerBalanceDTO(a.getOwnerName(), a.getBalance()))
                .orElse(null);
    }
}
