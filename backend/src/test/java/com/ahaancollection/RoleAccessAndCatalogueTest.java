package com.ahaancollection;

import com.ahaancollection.entity.Product;
import com.ahaancollection.entity.Role;
import com.ahaancollection.entity.User;
import com.ahaancollection.repository.ProductRepository;
import com.ahaancollection.repository.UserRepository;
import com.ahaancollection.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RoleAccessAndCatalogueTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    @WithMockUser(roles = "CATALOGUE_MANAGER")
    void catalogueManagerCanAccessProductsButIsBlockedFromCoupons() throws Exception {
        mockMvc.perform(get("/api/admin/products"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/coupons"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/coupons")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"BLOCKED10\",\"discountType\":\"PERCENTAGE\",\"discountValue\":10}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "MARKETING_MANAGER")
    void marketingManagerCanAccessCoupons() throws Exception {
        mockMvc.perform(get("/api/admin/coupons"))
                .andExpect(status().isOk());
    }

    @Test
    void unauthenticatedCheckoutIsBlocked() throws Exception {
        mockMvc.perform(post("/api/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pincode\":\"560001\",\"paymentMethod\":\"UPI\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void newlyAddedFlagReflectsRecentCreation() {
        Product recent = new Product();
        recent.setCreatedAt(LocalDateTime.now().minusDays(2));
        assertTrue(recent.isNewlyAdded());

        Product older = new Product();
        older.setCreatedAt(LocalDateTime.now().minusDays(15));
        assertFalse(older.isNewlyAdded());
    }

    @Test
    @Transactional
    void adminRolesExcludedFromCustomersListAndBlockedFromCustomerEndpoints() throws Exception {
        User owner = new User();
        owner.setName("Owner Account");
        owner.setEmail("owner-guard-" + System.currentTimeMillis() + "@ahaancollection.in");
        owner.setPasswordHash("hashed");
        owner.setRole(Role.OWNER);
        owner.setStatus("ACTIVE");
        owner = userRepository.save(owner);

        User staff = new User();
        staff.setName("Order Staff Account");
        staff.setEmail("staff-guard-" + System.currentTimeMillis() + "@ahaancollection.in");
        staff.setPasswordHash("hashed");
        staff.setRole(Role.ORDER_STAFF);
        staff.setStatus("ACTIVE");
        staff = userRepository.save(staff);

        User cust = new User();
        cust.setName("Real Customer");
        cust.setEmail("cust-guard-" + System.currentTimeMillis() + "@ahaancollection.in");
        cust.setPasswordHash("hashed");
        cust.setRole(Role.CUSTOMER);
        cust.setStatus("ACTIVE");
        cust = userRepository.save(cust);

        UserPrincipal ownerPrincipal = new UserPrincipal(owner);
        UserPrincipal staffPrincipal = new UserPrincipal(staff);

        mockMvc.perform(get("/api/admin/customers")
                        .with(SecurityMockMvcRequestPostProcessors.user(ownerPrincipal)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(cust.getEmail())))
                .andExpect(content().string(not(containsString(owner.getEmail()))))
                .andExpect(content().string(not(containsString(staff.getEmail()))));

        mockMvc.perform(get("/api/user/profile")
                        .with(SecurityMockMvcRequestPostProcessors.user(ownerPrincipal)))
                .andExpect(status().isForbidden())
                .andExpect(content().string(containsString("Owner (OWNER)")));

        mockMvc.perform(get("/api/wishlist")
                        .with(SecurityMockMvcRequestPostProcessors.user(staffPrincipal)))
                .andExpect(status().isForbidden())
                .andExpect(content().string(containsString("Order Staff (ORDER_STAFF)")));

        mockMvc.perform(get("/api/checkout/preview")
                        .with(SecurityMockMvcRequestPostProcessors.user(ownerPrincipal)))
                .andExpect(status().isForbidden())
                .andExpect(content().string(containsString("Owner (OWNER)")));
    }

    @Test
    @Transactional
    void registerAllowsMobileOnlyWithoutPasswordAndRequiresPasswordForEmail() throws Exception {
        String mobile = "9" + String.valueOf(System.currentTimeMillis()).substring(4, 13);
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Mobile User\",\"phone\":\"" + mobile + "\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Email No Pass\",\"email\":\"nopass-" + System.currentTimeMillis() + "@ahaancollection.in\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Password must be at least 6 characters")));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Neither\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "OWNER")
    @Transactional
    void cmsImageOnlyHeroSliderPersistsAndReturnsInHomeContent() throws Exception {
        mockMvc.perform(post("/api/admin/cms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Big Festival Sale\",\"placement\":\"HERO_SLIDER\",\"imageUrl\":\"/uploads/test-hero.jpg\",\"imageOnly\":true}"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"imageOnly\":true")));

        mockMvc.perform(get("/api/cms/home"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"imageOnly\":true")));
    }

    @Test
    @WithMockUser(roles = "OWNER")
    @Transactional
    void cmsStaticPagePersistsAndReturnsInHomePagesAndSlugEndpoint() throws Exception {
        String slug = "about-saree-" + System.currentTimeMillis();
        mockMvc.perform(post("/api/admin/cms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"About Saree\",\"slug\":\"" + slug + "\",\"placement\":\"STATIC_PAGE\",\"content\":\"Handwoven silk heritage.\",\"status\":\"PUBLISHED\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(slug)));

        mockMvc.perform(get("/api/cms/home"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"staticPages\"")))
                .andExpect(content().string(containsString(slug)));

        mockMvc.perform(get("/api/cms/pages"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(slug)));

        mockMvc.perform(get("/api/cms/pages/" + slug))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("About Saree")))
                .andExpect(content().string(containsString("Handwoven silk heritage.")));
    }

    @Test
    @WithMockUser(roles = "OWNER")
    @Transactional
    void cmsBlogPostsSupportOptionalImageAndNewestFirstOrder() throws Exception {
        mockMvc.perform(post("/api/admin/cms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"First Journal Post\",\"placement\":\"BLOG\",\"imageUrl\":\"/uploads/cms/journal-1.jpg\",\"content\":\"Care guide 1\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/uploads/cms/journal-1.jpg")));

        mockMvc.perform(post("/api/admin/cms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Second Journal No Image\",\"placement\":\"BLOG\",\"content\":\"Care guide 2\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("\"imageUrl\":null")));

        String homeJson = mockMvc.perform(get("/api/cms/home"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        int secondIdx = homeJson.indexOf("Second Journal No Image");
        int firstIdx = homeJson.indexOf("First Journal Post");
        org.junit.jupiter.api.Assertions.assertTrue(secondIdx >= 0 && firstIdx > secondIdx,
                "Expected newest blog post first in /api/cms/home");
    }
}
