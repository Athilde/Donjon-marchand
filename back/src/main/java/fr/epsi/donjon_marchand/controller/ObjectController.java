package fr.epsi.donjon_marchand.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.epsi.donjon_marchand.entity.Object;
import fr.epsi.donjon_marchand.service.ObjectService;

@RestController
@RequestMapping("/api/objets")
public class ObjectController {

	private final ObjectService objectService;

	public ObjectController(ObjectService objectService) {
		this.objectService = objectService;
	}

	@GetMapping
	public List<Object> listObjects() {
		return objectService.listObjects();
	}

	@PostMapping
	public ResponseEntity<Object> createObject(@RequestBody Object object) {
		return ResponseEntity.status(HttpStatus.CREATED).body(objectService.createObject(object));
	}

	@PutMapping("/{id}")
	public Object updateObject(@PathVariable Long id, @RequestBody Object object) {
		return objectService.updateObject(id, object);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteObject(@PathVariable Long id) {
		objectService.deleteObject(id);
		return ResponseEntity.noContent().build();
	}
}
