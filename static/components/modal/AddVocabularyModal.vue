<script>
export default {
  name: 'AddVocabularyModal',

  data() {
    return {
      visible: false
    };
  },

  methods: {
    open() {
      this.visible = true;
    },

    close() {
      this.visible = false;
    },

    select(type) {
      this.close();

      this.$emit('select', type);
    },

    handleKeydown(event) {
      if (event.key === 'Escape') {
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
  <div
      v-if="visible"
      class="modal-backdrop"
      @click.self="close"
  >
    <div
        class="modal-box"
        role="dialog"
        aria-modal="true"
    >
      <h5 class="modal-title mb-1">
        Add new vocabulary
      </h5>

      <p class="text-muted mb-4">
        Choose how you want to add content.
      </p>

      <div class="source-list">

        <button
            class="source-option"
            @click="select('manually')"
        >
          <i class="bi bi-file-earmark-plus source-icon"></i>

          <span>
            <strong>New vocabulary</strong>
            <small>Create a new vocabulary manually</small>
          </span>
        </button>

        <button
            class="source-option"
            @click="select('library')"
            disabled
        >
          <i class="bi bi-collection source-icon"></i>

          <span>
            <strong>From Library</strong>
            <small>Add an existing theme from the library</small>
          </span>
        </button>

        <button
            class="source-option"
            @click="select('pdf')"
            disabled
        >
          <i class="bi bi-file-earmark-pdf source-icon"></i>

          <span>
            <strong>PDF document</strong>
            <small>Import content from a PDF document</small>
          </span>
        </button>

        <button
            class="source-option"
            @click="select('youtube')"
            disabled
        >
          <i class="bi bi-youtube source-icon"></i>

          <span>
            <strong>YouTube video</strong>
            <small>Create vocabulary from a YouTube video</small>
          </span>
        </button>

        <button
            class="source-option"
            @click="select('external')"
            disabled
        >
          <i class="bi bi-globe source-icon"></i>

          <span>
            <strong>External resource</strong>
            <small>Add content from an external URL</small>
          </span>
        </button>

      </div>

      <div class="modal-actions">
        <button
            class="btn btn-sm btn-outline-secondary"
            @click="close"
        >
          Cancel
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
  z-index: 1050;
}

.modal-box {
  background: white;
  border-radius: 8px;
  padding: 24px;
  width: min(450px, calc(100% - 32px));
  box-shadow: 0 20px 40px rgb(0 0 0 / 20%);
}

.source-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.source-option {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
  border: 1px solid #dee2e6;
  border-radius: 6px;
  background: white;
  text-align: left;
  cursor: pointer;
}

.source-option:hover {
  background: #f8f9fa;
}

.source-icon {
  font-size: 1.4rem;
  width: 28px;
  text-align: center;
  flex-shrink: 0;
}

.source-option span {
  display: flex;
  flex-direction: column;
}

.source-option small {
  color: #6c757d;
  margin-top: 2px;
}

.modal-actions {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>