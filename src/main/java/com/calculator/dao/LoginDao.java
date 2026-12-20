package com.calculator.dao;
import com.calculator.model.Login;
import java.util.Optional;

public interface LoginDao 
{
    public Optional<Login> findById (String id);
    public Optional<Login> findByName (String name);
}
