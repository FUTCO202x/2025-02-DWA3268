package com.parcial.dos.parcialdos.account.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.parcial.dos.parcialdos.account.dto.AccountOwnerBalanceDTO;
import com.parcial.dos.parcialdos.account.dto.AccountRequestDTO;
import com.parcial.dos.parcialdos.account.dto.AccountResponseDTO;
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
        Account account = new Account(
                request.getNumeroCuenta(),
                request.getDueno(),
                request.getBalanceActual(),
                true
        );
        Account saved = repository.save(account);
        return toResponseDTO(saved);
    }

    @Override
    public List<AccountResponseDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AccountResponseDTO getById(Long id) {
        Account account = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada con ID: " + id));
        return toResponseDTO(account);
    }

    @Override
    public String update(Long id, AccountRequestDTO request) {
        Account account = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada"));

        String balanceAnterior = account.getBalance().toString();
        account.setBalance(request.getBalanceActual());
        repository.save(account);

        return String.format(
                "La cuenta %s fue actualizada: balanceAnterior=%s, balanceActual=%s",
                account.getAccountNumber(),
                balanceAnterior,
                request.getBalanceActual()
        );
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Cuenta no encontrada con ID: " + id);
        }
        repository.deleteById(id);
    }

    @Override
    public AccountOwnerBalanceDTO findByNumeroCuenta(String numeroCuenta) {
        final String cuentaLimpia = (numeroCuenta == null) ? "" : numeroCuenta.trim();
        System.out.println(">>> Buscando cuenta con número: [" + cuentaLimpia + "] (len=" + cuentaLimpia.length() + ")");

        Account account = repository.findByAccountNumber(cuentaLimpia)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada con número: " + cuentaLimpia));

        return new AccountOwnerBalanceDTO(
                account.getOwnerName(),
                account.getBalance()
        );
    }


    private AccountResponseDTO toResponseDTO(Account account) {
        return new AccountResponseDTO(
                account.getId(),
                account.getAccountNumber(),
                account.getOwnerName(),
                account.getBalance(),
                account.getActive()
        );
    }
}
