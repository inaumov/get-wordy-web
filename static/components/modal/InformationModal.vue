<script>
export default {
  name: 'InformationModal',

  data() {
    return {
      visible: false,
      title: '',
      message: ''
    };
  },

  methods: {
    open({title, message}) {
      this.title = title;
      this.message = message;
      this.visible = true;
    },

    close() {
      this.visible = false;
    },

    handleKeydown(event) {
      if (this.visible && event.key === 'Escape') this.close();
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
    <div class="modal-box" role="dialog" aria-modal="true">
      <h5 class="modal-title mb-3">{{ title }}</h5>
      <p class="mb-0">{{ message }}</p>
      <div class="modal-actions">
        <button class="btn btn-sm btn-secondary" @click="close">Close</button>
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
  width: min(420px, calc(100% - 32px));
  box-shadow: 0 20px 40px rgb(0 0 0 / 20%);
}

.modal-actions {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
}
</style>
