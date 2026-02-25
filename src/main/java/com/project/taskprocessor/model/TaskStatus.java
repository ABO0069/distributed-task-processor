package com.project.taskprocessor.model;

/**
 * Finite State Machine for task lifecycle:
 *
 *   QUEUED → RUNNING → SUCCESS
 *                  ↘ FAILED → RETRYING → (back to RUNNING)
 *                                    ↘ FAILED_PERMANENT
 */
public enum TaskStatus {
    QUEUED,
    RUNNING,
    SUCCESS,
    FAILED,
    RETRYING,
    FAILED_PERMANENT
}
