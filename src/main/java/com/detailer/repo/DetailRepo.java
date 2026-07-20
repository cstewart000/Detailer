package com.detailer.repo;

import com.detailer.domain.Detail;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DetailRepo extends JpaRepository<Detail, String> {
  @Query("select distinct d from Detail d join d.tags t where lower(t) like lower(concat('%', :q, '%'))")
  List<Detail> searchByTag(@Param("q") String q);

  @Query("""
      select distinct d from Detail d left join d.tags t
      where lower(d.title) like lower(concat('%', :q, '%'))
         or lower(d.contentText) like lower(concat('%', :q, '%'))
         or lower(t) like lower(concat('%', :q, '%'))
      """)
  List<Detail> search(@Param("q") String q);
}
