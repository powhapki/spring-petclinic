/*
 * Copyright 2012-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.owner;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.empty;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test class for {@link OwnerApiController}
 */
@WebMvcTest(OwnerApiController.class)
@DisabledInNativeImage
@DisabledInAotMode
class OwnerApiControllerTests {

	private static final int TEST_OWNER_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OwnerRepository owners;

	private Owner george() {
		Owner george = new Owner();
		george.setId(TEST_OWNER_ID);
		george.setFirstName("George");
		george.setLastName("Franklin");
		george.setAddress("110 W. Liberty St.");
		george.setCity("Madison");
		george.setTelephone("6085551023");
		PetType dog = new PetType();
		dog.setName("dog");
		Pet max = new Pet();
		max.setId(1);
		max.setName("Max");
		max.setType(dog);
		max.setBirthDate(LocalDate.of(2010, 9, 7));
		Visit visit = new Visit();
		visit.setDate(LocalDate.of(2013, 1, 1));
		visit.setDescription("rabies shot");
		max.addVisit(visit);
		george.addPet(max);
		return george;
	}

	@BeforeEach
	void setup() {
		given(this.owners.findById(TEST_OWNER_ID)).willReturn(Optional.of(george()));
		given(this.owners.findByLastNameStartingWith(anyString(), any(Pageable.class)))
			.willReturn(new PageImpl<>(List.of(george())));
	}

	@Test
	void listOwnersJson() throws Exception {
		mockMvc.perform(get("/api/owners").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.ownerList[0].id").value(TEST_OWNER_ID))
			.andExpect(jsonPath("$.ownerList[0].lastName").value("Franklin"))
			.andExpect(jsonPath("$.ownerList[0].pets[0].name").value("Max"));
	}

	@Test
	void listOwnersByLastNamePrefix() throws Exception {
		mockMvc.perform(get("/api/owners").param("lastName", "Fra").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.ownerList[0].lastName").value("Franklin"))
			.andExpect(jsonPath("$.ownerList[0].pets[0].name").value("Max"));
		verify(this.owners).findByLastNameStartingWith("Fra", Pageable.unpaged());
	}

	@Test
	void listOwnersByLastNameIgnoresSurroundingWhitespace() throws Exception {
		mockMvc.perform(get("/api/owners").param("lastName", " Franklin ").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON));
		verify(this.owners).findByLastNameStartingWith(eq("Franklin"), any(Pageable.class));
	}

	@Test
	void listOwnersWithoutLastNameSearchesAll() throws Exception {
		mockMvc.perform(get("/api/owners").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON));
		verify(this.owners).findByLastNameStartingWith(eq(""), any(Pageable.class));
	}

	@Test
	void listOwnersWithBlankLastNameSearchesAll() throws Exception {
		for (String lastName : List.of("", "   ")) {
			mockMvc.perform(get("/api/owners").param("lastName", lastName).accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.ownerList[0].id").value(TEST_OWNER_ID));
		}
		verify(this.owners, org.mockito.Mockito.times(2)).findByLastNameStartingWith("", Pageable.unpaged());
	}

	@Test
	void listOwnersNoMatchReturnsEmptyList() throws Exception {
		given(this.owners.findByLastNameStartingWith(eq("Unknown"), any(Pageable.class)))
			.willReturn(new PageImpl<>(List.of()));
		mockMvc.perform(get("/api/owners").param("lastName", "Unknown").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.ownerList", empty()));
	}

	@Test
	void showOwnerJson() throws Exception {
		mockMvc.perform(get("/api/owners/{ownerId}", TEST_OWNER_ID).accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.id").value(TEST_OWNER_ID))
			.andExpect(jsonPath("$.firstName").value("George"))
			.andExpect(jsonPath("$.city").value("Madison"))
			.andExpect(jsonPath("$.telephone").value("6085551023"))
			.andExpect(jsonPath("$.pets[0].name").value("Max"))
			.andExpect(jsonPath("$.pets[0].type.name").value("dog"))
			.andExpect(jsonPath("$.pets[0].visits[0].description").value("rabies shot"))
			.andExpect(jsonPath("$.pets[0].birthDate").value("2010-09-07"));
	}

	@Test
	void showOwnerWithoutPetsJson() throws Exception {
		Owner owner = george();
		owner.getPets().clear();
		given(this.owners.findById(TEST_OWNER_ID)).willReturn(Optional.of(owner));

		mockMvc.perform(get("/api/owners/{ownerId}", TEST_OWNER_ID).accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.id").value(TEST_OWNER_ID))
			.andExpect(jsonPath("$.pets", empty()));
	}

	@Test
	void showOwnerNotFound() throws Exception {
		given(this.owners.findById(99)).willReturn(Optional.empty());
		mockMvc.perform(get("/api/owners/{ownerId}", 99).accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isNotFound());
	}

}
