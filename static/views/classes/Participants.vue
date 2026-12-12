<script>
import {assignUser, revokeUser} from "@/js/participants-api.js";

export default {
  props: ['classInfo'],
  data() {
    return {
      newUserIdentity: "",
      inputError: "",
      submitState: 'ready',
      revokingUsers: [],
      assignErrorMessage: '',
      failedRevokeUsers: []
    };
  },
  methods: {
    async handleAssignUser() {
      const identity = this.newUserIdentity.trim();
      if (!identity) {
        this.inputError = "User identity cannot be empty!";
        return;
      }
      this.inputError = "";
      if (this.submitState !== 'ready') return;
      this.submitState = 'saving';
      this.assignErrorMessage = '';
      try {
        const response = await assignUser(this.classInfo?.classId, identity);
        if (!response?.ok) {
          this.assignErrorMessage = 'Participant could not be assigned.';
          return;
        }
        this.classInfo.participants.push(identity);
        if (this.newUserIdentity.trim() === identity) {
          this.newUserIdentity = "";
        }
      } catch {
        this.assignErrorMessage = 'Participant could not be assigned.';
      } finally {
        this.submitState = 'ready';
      }
    },
    async handleRevokeUser(userIdentity) {
      if (this.revokingUsers.includes(userIdentity)) return;
      this.revokingUsers.push(userIdentity);
      this.failedRevokeUsers = this.failedRevokeUsers.filter(user => user !== userIdentity);
      try {
        const response = await revokeUser(this.classInfo?.classId, userIdentity);
        if (!response?.ok) {
          this.failedRevokeUsers.push(userIdentity);
          return;
        }
        const index = this.classInfo.participants.indexOf(userIdentity);
        if (index !== -1) {
          this.classInfo.participants.splice(index, 1);
        }
      } catch {
        this.failedRevokeUsers.push(userIdentity);
      } finally {
        this.revokingUsers = this.revokingUsers.filter(user => user !== userIdentity);
      }
    }
  }
};
</script>

<template>
  <div class="class-access-container">
    <!-- assign new user (top & centered) -->
    <h5 class="pb-2 border-bottom">Participants</h5>
    <form class="d-flex align-items-center gap-2 pt-2 mb-3" @submit.prevent="handleAssignUser">
      <input
          v-model="newUserIdentity"
          type="text"
          class="form-control form-control-sm"
          placeholder="User identity, or email"
      />
      <button type="submit" class="btn btn-outline-success btn-sm btn-equals" style="width: 90px;" :disabled="submitState !== 'ready'">
        {{ submitState === 'saving' ? 'Assigning…' : 'Assign' }}
      </button>
    </form>
    <!-- users list (below) -->
    <div v-if="inputError" class="text-danger small" role="alert">{{ inputError }}</div>
    <div v-if="assignErrorMessage" class="text-danger small" role="alert">{{ assignErrorMessage }}</div>
    <h6 class="pt-3">{{ this.classInfo.participants?.length }} participant(s)</h6>
    <ul v-if="this.classInfo.participants.length > 0" class="access-list">
      <li class="py-2 d-flex align-items-center" v-for="user in this.classInfo.participants" :key="user">
        <div class="px-2 me-auto d-flex flex-column">
          <span>{{ user }}</span>
          <span v-if="failedRevokeUsers.includes(user)" class="text-danger small" role="alert">Could not revoke access for {{ user }}.</span>
        </div>
        <button class="btn btn-outline-danger btn-sm btn-equals" @click="handleRevokeUser(user)" :disabled="revokingUsers.includes(user)">{{ revokingUsers.includes(user) ? 'Revoking…' : 'Revoke' }}</button>
      </li>
    </ul>
    <p v-else class="text-muted text-center">No users assigned yet.</p>
  </div>
</template>

<style scoped>

.btn-equals {
  min-width: 68px
}

.access-list li {
  display: flex;
  justify-content: space-between;
}

.access-list li:hover {
  background-color: #f8f9fa;
}
</style>