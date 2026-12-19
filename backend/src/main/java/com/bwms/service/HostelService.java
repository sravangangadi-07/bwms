package com.bwms.service;
import com.bwms.entity.Hostel;
import com.bwms.exception.GlobalExceptionHandler.ResourceNotFoundException;
import com.bwms.repository.HostelRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
@Service
public class HostelService {
  private final HostelRepository repo;
  public HostelService(HostelRepository repo) { this.repo = repo; }
  public Page<Hostel> list(String q, int page, int size) {
    return repo.findByNameContainingIgnoreCase(q, PageRequest.of(page, size, Sort.by("name")));
  }
  public Hostel create(Hostel h) { h.id = null; return repo.save(h); }
  public Hostel update(Long id, Hostel in) {
    Hostel h = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Hostel not found"));
    h.name = in.name; h.address = in.address; h.wardenName = in.wardenName; h.contact = in.contact; h.active = in.active;
    return repo.save(h);
  }
  public void delete(Long id) { repo.deleteById(id); }
}
