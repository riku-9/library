package com.example.demo;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
public class SecurityConfig {
	
//	@Bean
//  public InMemoryUserDetailsManager userDetailsService() {
//		UserDetails taro = User
//				.withUsername("taro")
//				.password(passwordEncoder().encode("p@ss"))
//				.roles("USER")
//				.build();
//		
//		UserDetails hanako = User
//				.withUsername("hanako")
//				.password(passwordEncoder().encode("p@ss"))
//				.roles("ADMIN")
//				.build();
//		return new InMemoryUserDetailsManager(taro,hanako);
//      //ユーザ情報の設定
//  }
	
  @Bean
  public PasswordEncoder passwordEncoder(){
  	
		return new BCryptPasswordEncoder();
      //エンコーダーの設定
  } 
  
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
      http.formLogin(login -> login
    		  //ログイン処理のパス
          .loginProcessingUrl("/authenticate")
          //自作ログインページを呼び出すパス
          .loginPage("/login")
          //ログインに成功した時の遷移先
          .defaultSuccessUrl("/library.jp")
          //失敗した時の遷移先
          .failureUrl("/login?faild")
      )
      .authorizeHttpRequests(authz -> authz
          .requestMatchers("/login").permitAll()
          .requestMatchers("/admin").hasRole("ADMIN") 

          .anyRequest().authenticated()
      ) 
     //後述のlogoutなどの設定も必要ならここに追記していく
      .logout(logout -> logout
      		.logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
      		.logoutSuccessUrl("/login?logout")
      	); 

      return http.build();
  }
  
  @Bean
  public UserDetailsManager users(DataSource dataSource) { 
      //ユーザ名とパスワードの組み合わせを取得するSQL文
      String userQuery =
          "select username,password,enable from users where username = ?";
      //ユーザ名とロールの組み合わせを取得するSQL文
      String authoritiesQuery =
          "select username, role from users where username = ?";
      //DBからユーザ情報を取得する機能をインスタンス化
      JdbcUserDetailsManager udm = new JdbcUserDetailsManager(dataSource);
      //ユーザ情報を取得
      udm.setUsersByUsernameQuery(userQuery);
      udm.setAuthoritiesByUsernameQuery(authoritiesQuery);
  udm.setRolePrefix("ROLE_");
      //ユーザ情報を返す
      return udm;
  }

}
