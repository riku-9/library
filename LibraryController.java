package com.example.demo;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LibraryController {
    
    @Autowired
    private LibraryRepository rep;
    @Autowired
    private UsersRepository rep2;
    
    @Autowired
    private LibraryService libraryService;

    @GetMapping("/library.jp")
    public String getSite() {
        return "/library.jp";
    }

    @PostMapping("/save")
    public String postSave(@Validated @ModelAttribute Library library, BindingResult result, Model model, RedirectAttributes attrs) {
        if (result.hasErrors()) {
            return "create.html";
        }
        rep.save(library);
        attrs.addFlashAttribute("success", "データの登録に成功しました。");
        return "redirect:/list";
    }

    
 // 検索
    @GetMapping("/search")
    public String search(@ModelAttribute Library library, Model model) {

        List<Library> results = null;

        // 入力値が1つでもあれば検索実行
        boolean hasCondition =
                (library.getTitle() != null && !library.getTitle().isBlank()) ||
                (library.getAuthor() != null && !library.getAuthor().isBlank()) ||
                (library.getPublisher() != null && !library.getPublisher().isBlank());

        if (hasCondition) {
            results = libraryService.search(library);
        }

        model.addAttribute("library", library);
        model.addAttribute("libraryList", results); // null → 初期表示、検索結果 → 検索時

        return "search";
    }





    @GetMapping("/list")
    public String getList(Model model) {
        model.addAttribute("books", rep.findAll());
        return "libraryList.html";
    }

    @GetMapping("/create")
    public String getCreate(@ModelAttribute Library library, Model model) {
        return "libraryCreate.html";
    }

    //貸出処理 
    @PostMapping("/borrow/{id}")
    public String borrowBook(@PathVariable("id")  int id, @RequestParam("borrower") String borrower, RedirectAttributes attrs) {
        Optional<Library> bookOpt = rep.findById(id);
        if (bookOpt.isPresent()) {
            Library book = bookOpt.get();
            if (book.isBorrowed()) {
                attrs.addFlashAttribute("error", "この本はすでに貸し出されています。");
            } else {
                book.setBorrowed(true);
                book.setBorrower(borrower);
                rep.save(book);
                attrs.addFlashAttribute("success", "本を貸し出しました。");
            }
        } else {
            attrs.addFlashAttribute("error", "指定された本が見つかりません。");
        }
        return "redirect:/list";
    }

    // 返却処理 
    @PostMapping("/return/{id}")
    public String returnBook(@PathVariable("id") int id, RedirectAttributes attrs) {
        Optional<Library> bookOpt = rep.findById(id);
        if (bookOpt.isPresent()) {
            Library book = bookOpt.get();
            if (!book.isBorrowed()) {
                attrs.addFlashAttribute("error", "この本は貸し出されていません。");
            } else {
                book.setBorrowed(false);
                book.setBorrower(null);
                rep.save(book);
                attrs.addFlashAttribute("success", "本を返却しました。");
            }
        } else {
            attrs.addFlashAttribute("error", "指定された本が見つかりません。");
        }
        return "redirect:/list";
    }
    
    @GetMapping("/editdel/{id}")
    public String del(@PathVariable("id") int id, Model model, RedirectAttributes attrs) {
        rep.deleteById(id);
        attrs.addFlashAttribute("success", "削除に成功しました");
        return "redirect:/list";
    }

    
    

    
    
	@GetMapping("/login")
	public String getIndex1() {
		
		return "mylogin";
	}
	
	@GetMapping("/admin")
	public String getIndex2() {
	    
	    return "admin";

	}
	
	@PostMapping("/userSave")
	public String postSave(@ModelAttribute com.example.demo.Users users,BindingResult result ,RedirectAttributes attrs) {
		
		users.setPassword((new BCryptPasswordEncoder()).encode(users.getPassword()));
		rep2.save(users);
		attrs.addFlashAttribute("success", "登録に成功しました。"); 

		return "redirect:/admin";
	}
	
	
}
