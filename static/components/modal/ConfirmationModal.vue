<script>
export default {
  name: 'ConfirmationModal',

  data() {
    return {
      visible: false,
      loading: false,
      error: '',
      title: '',
      message: '',
      confirmLabel: 'Confirm',
      pendingLabel: 'Confirming…',
      onConfirm: null
    };
  },

  methods: {
    open({title, message, confirmLabel = 'Confirm', pendingLabel = 'Confirming…', onConfirm}) {
      this.title = title;
      this.message = message;
      this.confirmLabel = confirmLabel;
      this.pendingLabel = pendingLabel;
      this.onConfirm = onConfirm;
      this.error = '';
      this.loading = false;
      this.visible = true;
    },

    close() {
      if (this.loading) return;
      this.visible = false;
      this.error = '';
      this.onConfirm = null;
    },

    async submit() {
      if (this.loading || !this.onConfirm) return;

      this.loading = true;
      this.error = '';
      try {
        await this.onConfirm();
        this.loading = false;
        this.close();
      } catch (err) {
        this.error = err.message || 'Unexpected error. Please try again.';
        console.error(err);
      } finally {
        this.loading = false;
      }
    },

    handleKeydown(event) {
      if (this.visible && event.key === 'Escape' && !this.loading) {
        this.close();
      }
    }
  },

  mounted() {
    window.addEventListener('keydown', this.handleKeydown);
  },

  beforeUnmount() {
    window.removeEventListener('keydown', this.handleKeydown);
  }
};
</script>

<template>
  <div v-if="visible" class="modal-backdrop" @click.self="close">
    <div class="modal-box" role="dialog" aria-modal="true" :aria-busy="loading">
      <h5 class="modal-title mb-3">{{ title }}</h5>
      <p class="mb-2">{{ message }}</p>

      <div v-if="error" class="alert alert-danger py-2 mt-3 mb-0" role="alert">
        {{ error }}
      </div>

      <div class="modal-actions">
        <button class="btn btn-sm btn-outline-secondary" :disabled="loading" @click="close">
          Cancel
        </button>
        <button class="btn btn-sm btn-danger" :disabled="loading" @click="submit">
          {{ loading ? pendingLabel : confirmLabel }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgb(0 0 0 / 35%);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1060;
}

.modal-box {
  background: white;
  border-radius: 8px;
  padding: 24px;
  width: min(400px, calc(100% - 32px));
  box-shadow: 0 20px 40px rgb(0 0 0 / 20%);
}

.modal-actions {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
