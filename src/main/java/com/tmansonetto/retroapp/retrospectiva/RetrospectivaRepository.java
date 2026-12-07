package com.tmansonetto.retroapp.retrospectiva;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RetrospectivaRepository extends JpaRepository<Retrospectiva, Integer> {

    List<Retrospectiva> findAllByOrderByDataCriacaoDesc();


}
