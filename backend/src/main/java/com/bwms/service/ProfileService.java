package com.bwms.service;
import com.bwms.entity.BusinessProfile;
import com.bwms.repository.BusinessProfileRepository;
import org.springframework.stereotype.Service;
@Service
public class ProfileService {
  private final BusinessProfileRepository repo;
  public ProfileService(BusinessProfileRepository repo) { this.repo = repo; }
  public BusinessProfile get() { return repo.findAll().stream().findFirst().orElse(new BusinessProfile()); }
  public BusinessProfile save(BusinessProfile in) {
    BusinessProfile p = get();
    p.name = in.name; p.address = in.address; p.gstin = in.gstin; p.phone = in.phone; p.email = in.email;
    return repo.save(p);
  }
}
