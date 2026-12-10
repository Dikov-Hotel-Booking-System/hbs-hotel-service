package ru.mephi.hbs.hotel.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.authorization.method.AuthorizationManagerBeforeMethodInterceptor;
import org.springframework.security.core.context.SecurityContextHolder;
import ru.mephi.hbs.hotel.model.api.request.CreateHotelApiRequest;
import ru.mephi.hbs.hotel.service.CreateHotelService;
import ru.mephi.hbs.hotel.service.DeleteHotelService;
import ru.mephi.hbs.hotel.service.GetHotelsService;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class HotelControllerAuthorizationTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Вызов метода создания отеля требует роли администратора")
    void createHotel_withUserRole_shouldDenyAccessBeforeCallingService() {
        CreateHotelService createHotelService = mock(CreateHotelService.class);
        HotelController target = new HotelController(
                mock(GetHotelsService.class),
                createHotelService,
                mock(DeleteHotelService.class)
        );
        ProxyFactory proxyFactory = new ProxyFactory(target);
        proxyFactory.addAdvisor(AuthorizationManagerBeforeMethodInterceptor.preAuthorize());
        HotelController controller = (HotelController) proxyFactory.getProxy();
        CreateHotelApiRequest request = CreateHotelApiRequest.builder()
                .name("name")
                .address("address")
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new TestingAuthenticationToken("user", null, "ROLE_USER")
        );

        assertThrows(AccessDeniedException.class, () -> controller.createHotel(request));
        verifyNoInteractions(createHotelService);
    }

}
