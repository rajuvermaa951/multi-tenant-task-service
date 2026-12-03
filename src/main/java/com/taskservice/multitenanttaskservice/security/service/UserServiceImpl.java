package com.taskservice.multitenanttaskservice.security.service;

import com.taskservice.multitenanttaskservice.auth.SecurityUserContext;
import com.taskservice.multitenanttaskservice.auth.UserContext;
import com.taskservice.multitenanttaskservice.dto.ApiResponse;
import com.taskservice.multitenanttaskservice.dto.CommonUtils;
import com.taskservice.multitenanttaskservice.dto.SignupRequestDTO;
import com.taskservice.multitenanttaskservice.dto.enums.UserType;
import com.taskservice.multitenanttaskservice.dto.role.RoleResponseDto;
import com.taskservice.multitenanttaskservice.dto.user.TenantUserDto;
import com.taskservice.multitenanttaskservice.dto.user.UserResponseDto;
import com.taskservice.multitenanttaskservice.entity.Users.User;
import com.taskservice.multitenanttaskservice.entity.security.Role;
import com.taskservice.multitenanttaskservice.entity.tenant.Tenant;
import com.taskservice.multitenanttaskservice.exception.ResourceNotFoundException;
import com.taskservice.multitenanttaskservice.exception.TenantNotFoundException;
import com.taskservice.multitenanttaskservice.exception.UserAlreadyExistsException;
import com.taskservice.multitenanttaskservice.repository.UserRepository;
import com.taskservice.multitenanttaskservice.repository.security.RoleRepository;
import com.taskservice.multitenanttaskservice.repository.tenant.TenantRepository;
import com.taskservice.multitenanttaskservice.security.dto.LoginRequestDto;
import com.taskservice.multitenanttaskservice.security.dto.RefreshTokenRequestDto;
import com.taskservice.multitenanttaskservice.security.entity.RefreshToken;
import com.taskservice.multitenanttaskservice.security.userdetails.CustomUserDetails;
import com.taskservice.multitenanttaskservice.security.userdetails.CustomUserDetailsService;
import com.taskservice.multitenanttaskservice.security.utils.JwtUtils;
import com.taskservice.multitenanttaskservice.utils.Status;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UsersService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final TenantRepository tenantRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenService refreshTokenService;
    private final CustomUserDetailsService customUserDetailsService;
    
    
    @Override
    public ResponseEntity<ApiResponse<?>> login(LoginRequestDto loginRequestDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDto.getUsername(), loginRequestDto.getPassword()
                )
        );
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        if(userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String token = jwtUtils.generateToken(userDetails.getUsername(),
                userDetails.getAuthorities(),
                userDetails.getUserCode(),
                userDetails.getUserType(),
                userDetails.getTenantId());
        
        String refreshToken = refreshTokenService.createRefreshToken(
                userDetails.getUser()
        );
        
        Map<String,Object> map = new HashMap<>();
        map.put("token", token);
        map.put("refreshToken", refreshToken);
        map.put("userCode", userDetails.getUserCode());
        
        return ApiResponse.generateSuccessRes(map);
    }
    
    @Override
    public ResponseEntity<ApiResponse<?>> signup(SignupRequestDTO signupRequestDTO) {
        
        Tenant tenant = tenantRepository.findById(signupRequestDTO.getTenantId())
                        .orElseThrow(() -> new TenantNotFoundException("tenant not found"));
        userRepository.findByEmail(signupRequestDTO.getEmail())
                .ifPresent((user) -> {
                    throw new UserAlreadyExistsException("User already exists");});
        User user = new User();
        user.setTenant(tenant);
        user.setEmail(signupRequestDTO.getEmail());
        user.setPassword(passwordEncoder.encode(signupRequestDTO.getPassword()));
        user.setName(signupRequestDTO.getName());
//        user.setUserType(signupRequestDTO.get);
        user.setMobile(signupRequestDTO.getMobile());
        userRepository.save(user);
        user.setUserCode("USR"+String.format("%06d", user.getId()));
        user.setCreatedAt(LocalDateTime.now());
        user.setCreatedBy("Raju Verma");
        user.setStatus(Status.ACTIVE);
        user.setIsDeleted(false);
        userRepository.save(user);
        return ApiResponse.generateSuccessRes(null);
    }
    
    @Override
    public ResponseEntity<ApiResponse<?>> getMyInformation(CustomUserDetails userDetails) {
        Map<String,Object> map = new HashMap<>();
        map.put("userId", userDetails.getUserCode());
        map.put("userType",userDetails.getUserType());
        map.put("email",userDetails.getUsername());
        map.put("tenantId", userDetails.getTenantId());
        
        List<String> authorities = CommonUtils.isNullOrEmpty(userDetails.getAuthorities()) ?
                 new ArrayList<>() :
                 userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        
        List<String> roles = authorities.stream()
                .filter(a -> a.toUpperCase().startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .toList();
        
        List<String> permissions = authorities.stream()
                .filter(a -> !a.startsWith("ROLE_"))
                .toList();
        
        map.put("roles",roles);
        map.put("permissions",permissions);
        return ApiResponse.generateSuccessRes(map);
    }
    
    @Override
    public ResponseEntity<ApiResponse<?>> getTenantUsers(TenantUserDto dto) {
        UserContext userContext = SecurityUserContext.getCurrentUser();
        String currentUserType = userContext.userType();
        Long tenantId = userContext.tenantId();
        
        if(UserType.SA.toString().equals(currentUserType)) {
            if(dto.getTenantId() == null) {
                return ApiResponse.generateFailedRes("tenantId is required");
            }
            tenantId = dto.getTenantId();
        }
        
        List<User> usersList = userRepository.findByTenantIdAndIsDeletedFalse(tenantId);
        if(CommonUtils.isNullOrEmpty(usersList)) {
            return ApiResponse.generateSuccessRes(null);
        }
        
        List<UserResponseDto> responseList = new ArrayList<>();
        for(User user : usersList) {
            UserResponseDto userResponseDto = new UserResponseDto();
            userResponseDto.setId(user.getId());
            userResponseDto.setUserName(user.getName());
            userResponseDto.setUserCode(user.getUserCode());
            userResponseDto.setMobile(user.getMobile());
            userResponseDto.setEmail(user.getEmail());
            userResponseDto.setTenantId(user.getTenant().getId());
            userResponseDto.setStatus(user.getStatus());
            
            Set<RoleResponseDto> roleList = new HashSet<>();
            for(Role role : user.getRoles()) {
                RoleResponseDto roleResponseDto = new RoleResponseDto();
                roleResponseDto.setId(role.getId());
                roleResponseDto.setRoleName(role.getRoleName());
                roleList.add(roleResponseDto);
            }
            userResponseDto.setRoles(roleList);
            responseList.add(userResponseDto);
            
        }
        return ApiResponse.generateSuccessRes(responseList);
    }
    
    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TENANT_ADMIN')")
    public ResponseEntity<ApiResponse<?>> createTenantUser(TenantUserDto dto) {
        UserContext userContext = SecurityUserContext.getCurrentUser();
        String currentUserEmail = userContext.email();
        String currentUserType = userContext.userType();
        Long tenantId = userContext.tenantId();
        
        if(UserType.SA.toString().equals(currentUserType)) {
            if(dto.getTenantId() == null) {
                return ApiResponse.generateFailedRes("tenantId is required");
            }
            tenantId = dto.getTenantId();
        }
        Tenant tenant = tenantRepository.findByIdAndIsDeletedFalse(tenantId).orElseThrow(
                ()-> new ResourceNotFoundException("tenant not found")
        );
        
        Optional<User> existingEmail =  userRepository.findByEmailAndTenantAndIsDeletedFalse(
                dto.getEmail(), tenant);
        if(existingEmail.isPresent()) {
            return ApiResponse.generateFailedRes("email already exists");
        }
        
        User user = new User();
        user.setUserType(dto.getUserType());
        user.setEmail(dto.getEmail());
        user.setMobile(dto.getMobile());
        user.setName(dto.getName());
        user.setTenant(tenant);
        user.setPassword(passwordEncoder.encode("Test@1234"));
        
        user.setCreatedAt(LocalDateTime.now());
        user.setCreatedBy(currentUserEmail);
        user.setStatus(dto.getStatus());
        user.setIsDeleted(false);
        
        Set<Role> roles = roleRepository.findByIdInAndIsDeletedFalse(dto.getRoleIds());
        user.setRoles(roles);
        
        userRepository.save(user);
        
        user.setUserCode("USR"+String.format("%06d", user.getId()));
      
        userRepository.save(user);
        
        return ApiResponse.generateSuccessRes(null);
    }
    
    @Override
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'TENANT_ADMIN')")
    public ResponseEntity<ApiResponse<?>> updateTenantUser(Long id, TenantUserDto dto) {
      
        
        UserContext userContext = SecurityUserContext.getCurrentUser();
        String currentUserEmail = userContext.email();
        String currentUserType = userContext.userType();
        Long tenantId = userContext.tenantId();
        
        if(UserType.SA.toString().equals(currentUserType)) {
            if(dto.getTenantId() == null) {
                return ApiResponse.generateFailedRes("tenantId is required");
            }
            tenantId = dto.getTenantId();
        }
        Tenant tenant = tenantRepository.findByIdAndIsDeletedFalse(tenantId).orElseThrow(
                ()-> new ResourceNotFoundException("tenant not found")
        );
        User user =  userRepository.findByIdAndTenantAndIsDeletedFalse(
                id, tenant).orElseThrow(
                        ()-> new ResourceNotFoundException("user not found")
        );
        
        user.setUserType(dto.getUserType());
        user.setEmail(dto.getEmail());
        user.setMobile(dto.getMobile());
        user.setName(dto.getName());
        user.setTenant(tenant);
        
        Set<Role> roles = roleRepository.findByIdInAndIsDeletedFalse(dto.getRoleIds());
        user.setRoles(roles);
        
        user.setUpdatedAt(LocalDateTime.now());
        user.setUpdatedBy(currentUserEmail);
        user.setStatus(dto.getStatus());
    
        userRepository.save(user);
        
        return ApiResponse.generateSuccessRes(null);
    }
    
    @Override
    public ResponseEntity<ApiResponse<?>> deleteTenantUser(Long id, TenantUserDto dto) {
        
        
        
        UserContext userContext = SecurityUserContext.getCurrentUser();
        String currentUserEmail = userContext.email();
        String currentUserType = userContext.userType();
        Long tenantId = userContext.tenantId();
        
        if(UserType.SA.toString().equals(currentUserType)) {
            if(dto.getTenantId() == null) {
                return ApiResponse.generateFailedRes("tenantId is required");
            }
            tenantId = dto.getTenantId();
        }
        Tenant tenant = tenantRepository.findByIdAndIsDeletedFalse(tenantId).orElseThrow(
                ()-> new ResourceNotFoundException("tenant not found")
        );
        User user =  userRepository.findByIdAndTenantAndIsDeletedFalse(
                id, tenant).orElseThrow(
                ()-> new ResourceNotFoundException("user not found")
        );
        
        user.setIsDeleted(true);
        user.setDeletedAt(LocalDateTime.now());
        user.setDeletedBy(currentUserEmail);
        
        return ApiResponse.generateSuccessRes(null);
    }
    
    @Override
    public ResponseEntity<ApiResponse<?>> getUser(Long id) {
        User user = userRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() ->  new ResourceNotFoundException("user not found"));
        
        UserResponseDto userResponseDto = new UserResponseDto();
        userResponseDto.setId(user.getId());
        userResponseDto.setUserName(user.getName());
        userResponseDto.setUserCode(user.getUserCode());
        userResponseDto.setMobile(user.getMobile());
        userResponseDto.setEmail(user.getEmail());
        userResponseDto.setTenantId(user.getTenant().getId());
        
        Set<RoleResponseDto> roleList = new HashSet<>();
        for(Role role : user.getRoles()) {
            RoleResponseDto roleResponseDto = new RoleResponseDto();
            roleResponseDto.setId(role.getId());
            roleResponseDto.setRoleName(role.getRoleName());
            roleList.add(roleResponseDto);
        }
        userResponseDto.setRoles(roleList);
        
        return ApiResponse.generateSuccessRes(userResponseDto);
    }
    
    @Override
    public ResponseEntity<ApiResponse<?>> refreshToken(RefreshTokenRequestDto refreshDto) {
        
        RefreshToken refreshToken = refreshTokenService.findUserByRefreshToken(refreshDto.getRefreshToken());
        if(refreshToken == null) {
            return ApiResponse.generateFailedRes("refresh token not found");
        } else if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            return ApiResponse.generateFailedRes("refresh token expired");
        }
        
        User user = refreshToken.getUser();
        
        CustomUserDetails userDetails = customUserDetailsService.loadUserByUserCode(user.getUserCode());
        if(userDetails == null) {
            return ApiResponse.generateFailedRes("User not found with refresh token");
        }
        String token = jwtUtils.generateToken(userDetails.getUsername(),
                userDetails.getAuthorities(),
                userDetails.getUserCode(),
                userDetails.getUserType(),
                userDetails.getTenantId());
        
        Map<String,Object> map = new HashMap<>();
        map.put("token", token);
        map.put("userCode", userDetails.getUserCode());
        return ApiResponse.generateSuccessRes(map);
    }
}
