package com.pos.system.repository;

import com.pos.system.exceptions.UserException;
import com.pos.system.modal.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface BranchRepository extends JpaRepository<Branch,Long> {

  List<Branch> findByStoreId(Long storeId) throws UserException;

}
