package com.javabuilder.backendservice.repository;

import com.javabuilder.backendservice.entity.RedisToken;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RedisRepository extends CrudRepository<RedisToken, String> {
    RedisToken findByJwtId(String jwtId);
}
