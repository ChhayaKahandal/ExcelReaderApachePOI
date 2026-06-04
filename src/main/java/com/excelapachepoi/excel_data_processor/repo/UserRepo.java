package com.excelapachepoi.excel_data_processor.repo;

import com.excelapachepoi.excel_data_processor.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepo extends JpaRepository<User, Long>
{
}
