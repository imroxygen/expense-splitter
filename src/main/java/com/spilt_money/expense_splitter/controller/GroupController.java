package com.spilt_money.expense_splitter.controller;

import com.spilt_money.expense_splitter.dto.GroupDto;
import com.spilt_money.expense_splitter.model.Group;
import com.spilt_money.expense_splitter.model.User;
import com.spilt_money.expense_splitter.repository.GroupRepository;
import com.spilt_money.expense_splitter.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserRepository userRepository;

    // -------------------- CREATE GROUP --------------------
    @PostMapping
    public ResponseEntity<GroupDto> createGroup(@Valid @RequestBody GroupDto dto) {
        User creator = userRepository.findById(dto.getCreatorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Creator not found"));

        List<User> members = userRepository.findAllById(dto.getMemberIds());

        Group group = new Group(null, dto.getName(), creator, members);
        Group savedGroup = groupRepository.save(group);

        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDto(savedGroup));
    }

    // -------------------- GET SINGLE GROUP --------------------
    @GetMapping("/{groupId}")
    public ResponseEntity<GroupDto> getGroup(@PathVariable Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        return ResponseEntity.ok(convertToDto(group));
    }

    // -------------------- GET ALL GROUPS --------------------
    @GetMapping
    public ResponseEntity<List<GroupDto>> getAllGroups() {
        List<GroupDto> groups = groupRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(groups);
    }

    // -------------------- UPDATE GROUP --------------------
    @PutMapping("/{groupId}")
    public ResponseEntity<GroupDto> updateGroup(@PathVariable Long groupId, @Valid @RequestBody GroupDto dto) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));

        User creator = userRepository.findById(dto.getCreatorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Creator not found"));

        List<User> members = userRepository.findAllById(dto.getMemberIds());

        group.setName(dto.getName());
        group.setCreator(creator);
        group.setMembers(members);

        Group updatedGroup = groupRepository.save(group);
        return ResponseEntity.ok(convertToDto(updatedGroup));
    }
    // -------------------- ADD MEMBER --------------------
    @PostMapping("/{groupId}/members/{userId}")
    public ResponseEntity<GroupDto> addMember(@PathVariable Long groupId, @PathVariable Long userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Avoid duplicate members
        if (!group.getMembers().contains(user)) {
            group.getMembers().add(user);
            groupRepository.save(group);
        }

        return ResponseEntity.ok(convertToDto(group));
    }
    // -------------------- REMOVE MEMBER --------------------
    @DeleteMapping("/{groupId}/members/{userId}")
    public ResponseEntity<GroupDto> removeMember(@PathVariable Long groupId, @PathVariable Long userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Prevent removing creator accidentally
        if (group.getCreator().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot remove the group creator");
        }

        group.getMembers().remove(user);
        groupRepository.save(group);

        return ResponseEntity.ok(convertToDto(group));
    }

    // -------------------- DELETE GROUP --------------------
    @DeleteMapping("/{groupId}")
    public ResponseEntity<Void> deleteGroup(@PathVariable Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Group not found"));
        groupRepository.delete(group);
        return ResponseEntity.noContent().build();
    }

    // -------------------- HELPER METHOD --------------------
    private GroupDto convertToDto(Group group) {
        GroupDto dto = new GroupDto();
        dto.setId(group.getId());
        dto.setName(group.getName());
        dto.setCreatorId(group.getCreator().getId());
        dto.setMemberIds(group.getMembers().stream().map(User::getId).collect(Collectors.toList()));
        return dto;
    }
}
