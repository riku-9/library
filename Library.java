package com.example.demo;

import java.sql.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "library")
public class Library {
    
    @Id
    private int id;
    
    private String title;
    private String author;
    private String publisher;
    private String isbn;
    private Date published;
    
    private boolean isBorrowed;  // 貸出状態（true: 貸出中, false: 利用可能）
    private String borrower;      // 借りた人の名前（オプション）
}
