// All API calls go through this file — change the base URL here and it updates everywhere.
const BASE_URL = "http://localhost:8080/api";

async function request(method, path, body) {
  const options = {
    method,
    headers: { "Content-Type": "application/json" },
  };
  if (body !== undefined) {
    options.body = JSON.stringify(body);
  }

  const response = await fetch(BASE_URL + path, options);

  if (response.status === 204) return null;

  const data = await response.json();

  if (!response.ok) {
    const message = data.error || "An error occurred";
    throw new Error(message);
  }

  return data;
}

// Tasks
export const getTasks = (params = {}) => {
  const query = new URLSearchParams(params).toString();
  return request("GET", `/tasks${query ? "?" + query : ""}`);
};
export const getTask   = (id)       => request("GET",    `/tasks/${id}`);
export const createTask = (task)    => request("POST",   "/tasks", task);
export const updateTask = (id, task)=> request("PUT",    `/tasks/${id}`, task);
export const deleteTask = (id)      => request("DELETE", `/tasks/${id}`);

// Comments
export const getComments   = (taskId)             => request("GET",    `/tasks/${taskId}/comments`);
export const addComment    = (taskId, comment)    => request("POST",   `/tasks/${taskId}/comments`, comment);
export const deleteComment = (taskId, commentId)  => request("DELETE", `/tasks/${taskId}/comments/${commentId}`);

// Subtasks
export const getSubtasks    = (taskId)          => request("GET",    `/tasks/${taskId}/subtasks`);
export const createSubtask  = (taskId, subtask) => request("POST",   `/tasks/${taskId}/subtasks`, subtask);
export const deleteSubtask  = (taskId, id)      => request("DELETE", `/tasks/${taskId}/subtasks/${id}`);

// Tags
export const getTags          = ()              => request("GET",    "/tags");
export const createTag        = (tag)           => request("POST",   "/tags", tag);
export const deleteTag        = (id)            => request("DELETE", `/tags/${id}`);
export const addTagToTask     = (tagId, taskId) => request("POST",   `/tags/${tagId}/tasks/${taskId}`);
export const removeTagFromTask= (tagId, taskId) => request("DELETE", `/tags/${tagId}/tasks/${taskId}`);

export const updateSubtaskStatus = (taskId, subtaskId, status) =>
  request("PATCH", `/tasks/${taskId}/subtasks/${subtaskId}/status`, { status });
