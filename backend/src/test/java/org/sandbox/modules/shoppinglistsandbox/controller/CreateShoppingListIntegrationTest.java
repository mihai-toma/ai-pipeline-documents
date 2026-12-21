package org.sandbox.modules.shoppinglistsandbox.controller;

import org.junit.jupiter.api.Test;
import org.sandbox.modules.shoppinglistsandbox.entity.ShoppingList;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** POST /shopping-lists (task 02, changed in task 04). */
class CreateShoppingListIntegrationTest extends ControllerIntegrationTestBase {

    @Test
    void validRequestCreatesActiveListWithNoItems() throws Exception {
        long before = lists.count();

        ResultActions result = postJson("/shopping-lists", "{\"name\":\"Party\",\"description\":\"Saturday\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Party"))
                .andExpect(jsonPath("$.description").value("Saturday"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.itemCount").value(0))
                .andExpect(jsonPath("$.price").doesNotExist());

        long id = idOf(result);
        result.andExpect(header().string("Location", "/shopping-lists/" + id));
        assertThat(lists.count()).isEqualTo(before + 1);
        ShoppingList saved = lists.findById(id).orElseThrow();
        assertThat(saved.getName()).isEqualTo("Party");
        assertThat(saved.isActive()).isTrue();
    }

    @Test
    void descriptionIsOptional() throws Exception {
        postJson("/shopping-lists", "{\"name\":\"Party\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").value(nullValue()));
        postJson("/shopping-lists", "{\"name\":\"Party\",\"description\":null}")
                .andExpect(status().isCreated());
    }

    @Test
    void duplicateNamesAreAllowed() throws Exception {
        long first = idOf(postJson("/shopping-lists", "{\"name\":\"Twin\"}").andExpect(status().isCreated()));
        long second = idOf(postJson("/shopping-lists", "{\"name\":\"Twin\"}").andExpect(status().isCreated()));
        assertThat(second).isNotEqualTo(first);
    }

    @Test
    void clientSentIdActiveAndPriceAreIgnored() throws Exception {
        ResultActions result = postJson("/shopping-lists",
                "{\"name\":\"Party\",\"id\":999999,\"active\":false,\"price\":12.5,\"unknown\":1}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.price").doesNotExist());
        assertThat(idOf(result)).isNotEqualTo(999999L);
    }

    @Test
    void nameAndDescriptionAtMaxLengthAreAccepted() throws Exception {
        String max = "a".repeat(255);
        postJson("/shopping-lists", "{\"name\":\"" + max + "\",\"description\":\"" + max + "\"}")
                .andExpect(status().isCreated());
    }

    @Test
    void invalidRequestGivesBadRequestAndCreatesNothing() throws Exception {
        long before = lists.count();
        String tooLong = "a".repeat(256);

        postJson("/shopping-lists", "{\"name\":\"" + tooLong + "\"}").andExpect(status().isBadRequest());
        postJson("/shopping-lists", "{\"name\":\"x\",\"description\":\"" + tooLong + "\"}")
                .andExpect(status().isBadRequest());
        postJson("/shopping-lists", "{\"description\":\"no name\"}").andExpect(status().isBadRequest());
        postJson("/shopping-lists", "{\"name\":null}").andExpect(status().isBadRequest());
        postJson("/shopping-lists", "{\"name\":\"\"}").andExpect(status().isBadRequest());
        postJson("/shopping-lists", "{\"name\":\"   \"}").andExpect(status().isBadRequest());
        postJson("/shopping-lists", "{}").andExpect(status().isBadRequest());
        postJson("/shopping-lists", "{not json").andExpect(status().isBadRequest());
        postJson("/shopping-lists", "").andExpect(status().isBadRequest());

        assertThat(lists.count()).isEqualTo(before);
    }

    @Test
    void wrongContentTypeGivesUnsupportedMediaType() throws Exception {
        mvc.perform(post("/shopping-lists").contentType(MediaType.TEXT_PLAIN).content("{\"name\":\"x\"}"))
                .andExpect(status().isUnsupportedMediaType());
    }
}
