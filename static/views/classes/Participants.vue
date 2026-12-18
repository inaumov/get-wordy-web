<script>
import {assignUser, revokeUser} from "@/js/participants-api.js";
import ConfirmationModal from "@/components/modal/ConfirmationModal.vue";

export default {
  components: {
    ConfirmationModal
  },
  props: ['classInfo'],
  data() {
    return {
      newUserIdentity: "",
      inputError: "",
      submitState: 'ready',
      revokingUsers: [],
      assignErrorMessage: ''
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
    requestRevokeUser(userIdentity) {
      this.$refs.confirmationModal.open({
        title: 'Revoke participant access?',
        message: `Remove ${userIdentity} from this class? They will lose access to this class.`,
        confirmLabel: 'Revoke access',
        pendingLabel: 'Revoking…',
        onConfirm: () => this.handleRevokeUser(userIdentity)
      });
    },
    async handleRevokeUser(userIdentity) {
      if (this.revokingUsers.includes(userIdentity)) return;
      this.revokingUsers.push(userIdentity);
      try {
        const response = await revokeUser(this.classInfo?.classId, userIdentity);
        if (!response?.ok) {
          throw new Error(`Could not revoke access for ${userIdentity}.`);
        }
        const index = this.classInfo.participants.indexOf(userIdentity);
        if (index !== -1) {
          this.classInfo.participants.splice(index, 1);
        }
      } finally {
        this.revokingUsers = this.revokingUsers.filter(user => user !== userIdentity);
      }
    }
  }
};
</script>

<template>
  <div>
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
        </div>
        <button class="btn btn-outline-danger btn-sm btn-equals" @click="requestRevokeUser(user)" :disabled="revokingUsers.includes(user)">{{ revokingUsers.includes(user) ? 'Revoking…' : 'Revoke' }}</button>
      </li>
    </ul>
    <p v-else class="text-muted text-center">No users assigned yet.</p>
  </div>
  <ConfirmationModal ref="confirmationModal"/>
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
