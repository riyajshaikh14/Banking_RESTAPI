package com.sbbank.banking_app.services.impl;

import com.sbbank.banking_app.dto.AccountDto;
import com.sbbank.banking_app.entity.Account;
import com.sbbank.banking_app.exception.AccountException;
import com.sbbank.banking_app.mapper.AccountMapper;
import com.sbbank.banking_app.repository.AccountRepository;
import com.sbbank.banking_app.services.AccountService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements AccountService {

    private AccountRepository accountRepository ;

    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public AccountDto createAccount(AccountDto accountDto) {
        Account account = AccountMapper.mapToAccount(accountDto);
        Account savedAccount = accountRepository.save(account);
        return AccountMapper.mapToAccountDto(savedAccount);
    }

    @Override
    public AccountDto getAccountById(long id) {
       Account account = accountRepository.findById(id).orElseThrow(() -> new AccountException("Account does not exists"));

        return AccountMapper.mapToAccountDto(account);
    }

    @Override
    public AccountDto deposit(long id, double amount) {
        Account account = accountRepository.findById(id).orElseThrow(() -> new AccountException("Account does not exists"));

        double total = account.getBalance() + amount;
        account.setBalance(total);

        Account savedAccount= accountRepository.save(account);
        return  AccountMapper.mapToAccountDto(savedAccount);


    }

    @Override
    public AccountDto withdraw(long id, double amount) {
        Account account = accountRepository.findById(id).orElseThrow(() -> new AccountException("Account does not exists"));

        if (account.getBalance() < amount) {
            throw new RuntimeException("insufficent amount");
        }
            double total = account.getBalance() - amount ;
            account.setBalance(total);
          Account savedAccount =   accountRepository.save(account);
          return  AccountMapper.mapToAccountDto((savedAccount));
    }

    @Override
    public List<AccountDto> getAllAccounts() {
        List<Account> accounts = accountRepository.findAll();

        return accounts.stream().map((account)-> AccountMapper.mapToAccountDto(account))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteAccount(Long id) {
        Account account = accountRepository.findById(id).orElseThrow(() -> new AccountException("Account does not exists"));

        accountRepository.deleteById(id);

    }
}
