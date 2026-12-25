package com.pavan.college.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public class ProfileForm {
    @Pattern(regexp="^[0-9+ -]{10,15}$",message="Enter a valid phone number")
    private String phone;

    private String address;
    @Email
    private String email;
    public String getPhone(){return phone;} public void setPhone(String v){this.phone=v;}
    public String getAddress(){return address;} public void setAddress(String v){this.address=v;}
    public String getEmail(){return email;} public void setEmail(String v){this.email=v;}
}
