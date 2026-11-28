package com.portfolio.my_portfolio_backend.repository;

import com.portfolio.my_portfolio_backend.model.Skill;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
 @RequiredArgsConstructor
public class SkillRepositoryImpl implements ISkillRepository{

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Skill> skillRowMapper = (rs, numRow) -> {
        Skill skillInfo = new Skill();
        skillInfo.setId(rs.getLong("id"));
        skillInfo.setName(rs.getString("name"));
        skillInfo.setLevelPercentage(rs.getInt("level_percentage"));
        skillInfo.setIconClass(rs.getString("icon_class"));
        skillInfo.setPersonalInfoId(rs.getLong("personal_info_id"));
        return skillInfo;

    };

    @Override
    public Skill save(Skill skill) {
        if(skill.getId()==null){
            String sql = "Insert into skills (name, level_percentage,icon_class, personal_info_id)" +
                    "values (?,?,?,?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();

            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
                ps.setString(1,skill.getName());
                ps.setInt(2,skill.getLevelPercentage());
                ps.setString(3,skill.getIconClass());
                ps.setLong(4,skill.getPersonalInfoId());
                return ps;

            },keyHolder);
            skill.setId(Objects.requireNonNull(keyHolder.getKey()).longValue());

        }else{
            String sql = "UPDATE skills SET name = ?, level_percentage = ?, icon_class = ?, " +
                    "personal_info_id = ? WHERE id = ?";
            jdbcTemplate.update(sql,
                    skill.getName(),
                    skill.getLevelPercentage(),
                    skill.getIconClass(),
                    skill.getPersonalInfoId(),
                    skill.getId());
        }
        return null;
    }

    @Override
    public Optional<Skill> findById(Long id) {
        String sql = "Select * From skills where id=?";
        try {
            return  Optional.ofNullable(jdbcTemplate.queryForObject(sql,skillRowMapper, id));
        }catch (EmptyResultDataAccessException e){
            return  Optional.empty();
        }
    }

    @Override
    public List<Skill> findAll() {
        String sql = "Select * From skills";
        return jdbcTemplate.query(sql,skillRowMapper);
    }

    @Override
    public void deleteById(Long id) {
        String sql = "Delete From skills Where id= ?";
        jdbcTemplate.update(sql,id);

    }

    @Override
    public List<Skill> findByPersonalInfoId(Long personalInfoId) {
        String sql = "Select * from skill where personal_info_id = ?";
        return jdbcTemplate.query(sql,skillRowMapper, personalInfoId);

    }
}
