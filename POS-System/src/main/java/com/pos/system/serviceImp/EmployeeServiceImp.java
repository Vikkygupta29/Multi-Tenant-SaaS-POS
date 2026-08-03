package com.pos.system.serviceImp;

import com.pos.system.domain.UserRole;
import com.pos.system.exceptions.UserException;
import com.pos.system.mapper.UserMapper;
import com.pos.system.modal.Branch;
import com.pos.system.modal.Store;
import com.pos.system.modal.User;
import com.pos.system.payload.dto.UserDto;
import com.pos.system.repository.BranchRepository;
import com.pos.system.repository.StoreRepository;
import com.pos.system.repository.UserRepository;
import com.pos.system.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImp  implements EmployeeService {

    private final StoreRepository storeRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @Override
    public UserDto createStoreEmployee(UserDto employee, Long storeId) throws Exception {

        if (userRepository.findByEmail(employee.getEmail()) != null) {
            throw new Exception("Email already registered");
        }

        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new Exception("Store not found"));

        if (employee.getRole() != UserRole.ROLE_BRANCH_MANAGER) {
            throw new Exception("Only Branch Manager can be created from this endpoint");
        }

        if (employee.getBranchId() == null) {
            throw new Exception("Branch Id is required");
        }

        Branch branch = branchRepository.findById(employee.getBranchId())
                .orElseThrow(() -> new Exception("Branch not found"));

        User user = UserMapper.toEntity(employee);
        user.setStore(store);
        user.setBranch(branch);
        user.setPassword(passwordEncoder.encode(employee.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setLastLogin(LocalDateTime.now());

        User savedEmployee = userRepository.save(user);

        branch.setManager(savedEmployee);
        branchRepository.save(branch);

        return UserMapper.toDTO(savedEmployee);
    }

    @Override
    public UserDto createBranchEmployee(UserDto employee, Long branchId) throws Exception {

        if (userRepository.findByEmail(employee.getEmail()) != null) {
            throw new UserException("Email already registered");
        }

        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new Exception("Branch not found"));

        if (employee.getRole() != UserRole.ROLE_BRANCH_CASHIER &&
                employee.getRole() != UserRole.ROLE_BRANCH_MANAGER) {
            throw new Exception("Branch role not supported");
        }

        User user = UserMapper.toEntity(employee);

        user.setBranch(branch);

        // Set the store automatically
        user.setStore(branch.getStore());

        user.setPassword(passwordEncoder.encode(employee.getPassword()));

        User savedEmployee = userRepository.save(user);

        return UserMapper.toDTO(savedEmployee);
    }



    @Override
    public User updateEmployee(Long employeeId, UserDto employeeDetails) throws Exception {

        User existingEmployee = userRepository.findById(employeeId)
                .orElseThrow(() -> new Exception("Employee not found"));

        Branch branch = branchRepository.findById(employeeDetails.getBranchId())
                .orElseThrow(() -> new Exception("Branch not found"));

        existingEmployee.setFullName(employeeDetails.getFullName());
        existingEmployee.setEmail(employeeDetails.getEmail());
        existingEmployee.setPhone(employeeDetails.getPhone());
        existingEmployee.setRole(employeeDetails.getRole());

        existingEmployee.setBranch(branch);

        // Update store automatically
        existingEmployee.setStore(branch.getStore());

        // Encode password
        existingEmployee.setPassword(
                passwordEncoder.encode(employeeDetails.getPassword())
        );

        return userRepository.save(existingEmployee);
    }



    @Override
    public void deleteEmployee(Long employeeId) throws Exception {
       User employee = userRepository.findById(employeeId).orElseThrow(
               ()-> new Exception("employee not found")
       );
       userRepository.delete(employee);
    }

    @Override
    public List<UserDto> findStoreEmployees(Long storeId, UserRole userRole) throws Exception {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new Exception("store not found"));

        return userRepository.findByStore(store).stream().filter(
                user -> userRole==null || user.getRole()==userRole
        )
                .map(UserMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<UserDto> findBranchEmployees(Long branchId, UserRole role) throws Exception {

        branchRepository.findById(branchId)
                .orElseThrow(() -> new Exception("Branch not found"));

        return userRepository.findByBranchId(branchId)
                .stream()
                .filter(user -> role == null || user.getRole() == role)
                .map(UserMapper::toDTO)
                .collect(Collectors.toList());
    }
}
