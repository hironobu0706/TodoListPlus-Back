
package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.entity.LoginEntity;
import com.example.demo.model.LoginModel;
import com.example.demo.repository.LoginRepository;
import com.example.demo.request.RequestCustomerForm;
import com.example.demo.util.Hash;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

    @Mock
    LoginRepository loginRepository;

    @InjectMocks
    LoginService service;

    @Test
    void loginAuth_success() {
        LoginModel model = new LoginModel();
        model.setUser_id("1");
        String salt = Hash.generateSalt();
        model.setSolt(salt);
        model.setPassword(Hash.hashPassword("password", salt));

        when(loginRepository.loginAuth("a")).thenReturn(model);

        LoginModel result = service.loginAuth("a","password");

        assertNotNull(result);
        assertEquals("1", result.getUser_id());
    }

    @Test
    void loginAuth_notFound() {
        when(loginRepository.loginAuth("a")).thenReturn(null);

        assertNull(service.loginAuth("a","b"));
    }

    @Test
    void createCustomer_success() {
        RequestCustomerForm req = new RequestCustomerForm();
        req.setMailAddress("test@test.com");
        req.setPassword("pass");
        req.setUserName("user");

        when(loginRepository.createCustomer(any())).thenReturn(1);

        assertEquals(1, service.createCustomer(req));

        ArgumentCaptor<LoginEntity> entityCaptor = ArgumentCaptor.forClass(LoginEntity.class);
        verify(loginRepository).createCustomer(entityCaptor.capture());
        LoginEntity entity = entityCaptor.getValue();
        assertTrue(Hash.passwordMatches("pass", entity.getSolt(), entity.getPassword()));
        assertNotEquals("pass", entity.getPassword());
    }

    @Test
    void loginAuth_password_notmatch() {
        LoginModel model = new LoginModel();
        model.setUser_id("1");
        String salt = Hash.generateSalt();
        model.setSolt(salt);
        model.setPassword(Hash.hashPassword("different password", salt));

        when(loginRepository.loginAuth("a")).thenReturn(model);

        assertNull(service.loginAuth("a","password"));
    }

    @Test
    void loginAuth_withoutSalt_isRejected() {
        LoginModel model = new LoginModel();
        model.setUser_id("1");
        model.setPassword("5e884898da28047151d0e56f8dc6292773603d0d6aabbdd62a11ef721d1542d8");
        when(loginRepository.loginAuth("a")).thenReturn(model);

        assertNull(service.loginAuth("a", "password"));
    }
}
