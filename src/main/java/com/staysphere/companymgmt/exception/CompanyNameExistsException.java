package com.staysphere.companymgmt.exception;

public class CompanyNameExistsException extends RuntimeException{

    public CompanyNameExistsException(String msg){
        super(msg);
    }
}
