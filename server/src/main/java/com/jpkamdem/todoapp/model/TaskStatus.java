package com.jpkamdem.todoapp.model;

/**
 * Constants intentionally mirror the labels of the PostgreSQL enum "task_status"
 * (and therefore the values exposed in the JSON API).
 */
public enum TaskStatus {
    completed,
    not_completed
}