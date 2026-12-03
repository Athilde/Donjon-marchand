package fr.epsi.donjon_marchand.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import fr.epsi.donjon_marchand.entity.Object;
import fr.epsi.donjon_marchand.repository.ObjectRepository;

@Service
public class ObjectService {

	private final ObjectRepository objectRepository;

	public ObjectService(ObjectRepository objectRepository) {
		this.objectRepository = objectRepository;
	}

	public List<Object> listObjects() {
		return objectRepository.findAll();
	}

	public Object createObject(Object object) {
		return objectRepository.save(object);
	}

	public Object updateObject(Long id, Object updatedObject) {
		Object object = findObjectById(id);
		object.setName(updatedObject.getName());
		object.setDescription(updatedObject.getDescription());
		object.setPrice(updatedObject.getPrice());
		return objectRepository.save(object);
	}

	public void deleteObject(Long id) {
		objectRepository.delete(findObjectById(id));
	}

	private Object findObjectById(Long id) {
		return objectRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Object not found"));
	}
}
