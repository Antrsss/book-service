package com.zgirskaya.bookservice.repository;

import com.zgirskaya.bookservice.domain.entity.Word;
import com.zgirskaya.bookservice.domain.enums.IsoLanguageName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface WordRepository extends JpaRepository<Word, String> {
    //Optional<Word> findByLemmaAndLanguage(String lemma, IsoLanguageName language);
    List<Word> findByLemmaInAndLanguage(Collection<String> lemmas, IsoLanguageName language);
}
