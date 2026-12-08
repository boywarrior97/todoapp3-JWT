package com.example.todoapp.application.task.repository;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.criteria.Predicate;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Repository;

import com.example.todoapp.application.task.entity.Task;
import com.example.todoapp.application.task.filters.CompletionFilter;

@Repository
public class TaskRepositoryCustomImpl implements TaskRepositoryCustom{
    @PersistenceContext
    private EntityManager entityManager;

    @Override public List<Task> findCompletedTasksCriteria() {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<Task> query = cb.createQuery(Task.class);

        Root<Task> root = query.from(Task.class);

        query.select(root)//return matching task entities 
            .where(cb.isTrue(root.get("completed"))); //where completed is true

        return entityManager.createQuery(query).getResultList();
    }

    @Override public Page<Task> findAllTasksCriteria(Pageable pageable){
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Task> query = cb.createQuery(Task.class);
        Root<Task> root = query.from(Task.class);

        query.select(root);

        List<Task> tasks = entityManager.createQuery(query)
        .setFirstResult((int) pageable.getOffset())
        .setMaxResults(pageable.getPageSize())
        .getResultList();

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Task> countRoot = countQuery.from(Task.class);

        countQuery.select(cb.count(countRoot));

        Long totalTasks = entityManager.createQuery(countQuery)
            .getSingleResult();

        return new PageImpl<>(tasks, pageable, totalTasks);
    }

    @Override public Page<Task> searchTasks(
            String keyword,
            CompletionFilter completionFilter,
            String sortBy,
            String direction,
            Pageable pageable){

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<Task> query = cb.createQuery(Task.class);
        Root<Task> root = query.from(Task.class);

        List<Predicate> predicates = new ArrayList<>();

        //SEARCH by title
        if (keyword!= null && !keyword.isBlank()) {
            predicates.add(
            cb.like(
                cb.lower(root.get("title")),
            "%"+ keyword.toLowerCase()+"%")
            );
        }

        //FILTER by completion status
        if(completionFilter == CompletionFilter.onlyCompleted){
            predicates.add(
                cb.isTrue(root.get("completed"))
            );
        }
        else if(completionFilter == CompletionFilter.onlyIncomplete){
            predicates.add(
                cb.isFalse(root.get("completed"))
            );
        }
        query.select(root)
            .where(predicates.toArray(new Predicate[0]));

        //4. Apply sorting
        if("desc".equalsIgnoreCase(direction)) {
            query.orderBy(cb.desc(root.get(sortBy)));
        }
        else{
            query.orderBy(cb.asc(root.get(sortBy)));
        }
        
        //5. Fetch requested page
        List<Task> tasks = entityManager.createQuery(query)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        //6. Build count query using the same filters
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Task> countRoot = countQuery.from(Task.class);

        List<Predicate> countPredicates = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            countPredicates.add(
                cb.like(
                    cb.lower(countRoot.get("title")),
                    "%"+keyword.toLowerCase()+"%"
                )
            );
        }

        if(completionFilter == CompletionFilter.onlyCompleted){
            countPredicates.add(cb.isTrue(countRoot.get("completed")));
        }
        else if (completionFilter == CompletionFilter.onlyIncomplete){
            countPredicates.add(cb.isFalse(countRoot.get("completed")));
        }
        countQuery.select(cb.count(countRoot))
                .where(countPredicates.toArray(new Predicate[0]));
        
        Long total = entityManager.createQuery(countQuery)
            .getSingleResult();
        
            //7. Return pageinated result
        return new PageImpl<>(tasks, pageable, total);
    }
}
