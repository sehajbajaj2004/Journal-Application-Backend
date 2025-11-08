package com.sehaj.journalApp.service;

import java.time.LocalDateTime;
import java.util.*;
import com.sehaj.journalApp.entity.JournalEntry;
import com.sehaj.journalApp.entity.User;
import com.sehaj.journalApp.repository.JournalEntryRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JournalEntryService {

    @Autowired
    private JournalEntryRepository journalEntryRepository;

    @Autowired
    private UserService userService;

    @Transactional
    public void saveEntry(JournalEntry journalEntry, String userName){
        User user = userService.findByUserName(userName);
        journalEntry.setDate(LocalDateTime.now());
        JournalEntry saved = journalEntryRepository.save(journalEntry);
        user.getJournalEntries().add(saved);
        userService.saveUser(user);
    }

    public void saveEntry(JournalEntry journalEntry){
        journalEntryRepository.save(journalEntry);
    }

    public List<JournalEntry> getAll(){
        return journalEntryRepository.findAll();
    }

    public Optional<JournalEntry> findById(ObjectId myId){
        return journalEntryRepository.findById(myId);
    }

    @Transactional
    public boolean deleteById(ObjectId myId, String userName){
        boolean removed = false;
        try {
            User user = userService.findByUserName(userName);
            removed = user.getJournalEntries().removeIf(x -> x.getId().equals(myId));
            if(removed){
                userService.saveUser(user);
                journalEntryRepository.deleteById(myId);
            }
        } catch (Exception e) {
            throw new RuntimeException("An error occured while deleting the entry", e);
        }
        return removed;
    }

    @Transactional
    public boolean deleteByTitle(String title, String userName) {
        boolean removed = false;
        try {
            User user = userService.findByUserName(userName);
            if (user == null) {
                return false;
            }

            // Find the entry with matching title
            JournalEntry entryToDelete = null;
            for (JournalEntry entry : user.getJournalEntries()) {
                if (entry.getTitle().equals(title)) {
                    entryToDelete = entry;
                    break;
                }
            }

            if (entryToDelete != null) {
                // Remove from user's journal entries list
                removed = user.getJournalEntries().removeIf(x -> x.getTitle().equals(title));

                if (removed) {
                    // Save user first
                    userService.saveUser(user);
                    // Then delete from journal repository
                    journalEntryRepository.deleteById(entryToDelete.getId());
                }
            }
        } catch (Exception e) {
            System.err.println("Error deleting entry by title: " + e.getMessage());
            throw new RuntimeException("An error occurred while deleting the entry by title", e);
        }
        return removed;
    }

}
