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

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

/**
 * Read-only JSON endpoints for owners.
 */
@Controller
class OwnerApiController {

	private final OwnerRepository owners;

	public OwnerApiController(OwnerRepository owners) {
		this.owners = owners;
	}

	@GetMapping("/api/owners")
	public @ResponseBody Owners listOwners(@RequestParam(required = false) String lastName) {
		String prefix = lastName == null ? "" : lastName.strip();
		Owners result = new Owners();
		result.getOwnerList().addAll(this.owners.findByLastNameStartingWith(prefix, Pageable.unpaged()).getContent());
		return result;
	}

	@GetMapping("/api/owners/{ownerId}")
	public @ResponseBody Owner showOwner(@PathVariable("ownerId") int ownerId) {
		return this.owners.findById(ownerId)
			.orElseThrow(
					() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found with id: " + ownerId));
	}

}
