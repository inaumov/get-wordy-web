<script>
import ConfirmationModal from "@/components/modal/ConfirmationModal.vue";

export default {
  name: 'PictureEditor',
  components: {
    ConfirmationModal
  },
  props: {
    vocabularyName: {
      type: String,
      required: true
    },
    currentPictureUrl: {
      type: String,
      default: ''
    },
    onSubmit: {
      type: Function,
      required: true
    },
    onRemove: {
      type: Function,
      required: true
    }
  },
  data() {
    return {
      visible: false,
      url: '',
      error: '',
      previewError: false,
      loading: false
    };
  },
  computed: {
    validUrl() {
      if (!this.url.trim()) return false;
      try {
        const parsed = new URL(this.url.trim());
        return ['http:', 'https:'].includes(parsed.protocol) && !!parsed.hostname;
      } catch {
        return false;
      }
    }
  },
  watch: {
    url() {
      this.previewError = false;
      this.error = '';
    }
  },
  methods: {
    open() {
      this.url = this.currentPictureUrl || '';
      this.error = '';
      this.previewError = false;
      this.visible = true;
    },
    close() {
      if (!this.loading) this.visible = false;
    },
    async save() {
      if (this.loading) return;

      if (!this.validUrl) {
        this.error = 'Enter a valid HTTP or HTTPS URL.';
        return;
      }
      this.loading = true;
      this.error = '';
      try {
        await this.onSubmit(this.url.trim());
        this.visible = false;
      } catch (err) {
        this.error = err.message || 'Could not save the picture. Please try again.';
      } finally {
        this.loading = false;
      }
    },
    requestRemove() {
      this.$refs.removeConfirmation.open({
        title: 'Remove vocabulary picture?',
        message: `Remove the picture for “${this.vocabularyName}”?`,
        confirmLabel: 'Remove picture',
        pendingLabel: 'Removing…',
        onConfirm: () => this.remove()
      });
    },
    async remove() {
      if (this.loading) return;

      this.loading = true;
      this.error = '';
      try {
        await this.onRemove();
        this.visible = false;
      } catch (err) {
        throw new Error(err.message || 'Could not remove the picture. Please try again.');
      } finally {
        this.loading = false;
      }
    }
  }
};
</script>

<template>
  <div v-if="visible" class="picture-modal-backdrop" @click.self="close">
    <div class="picture-modal" role="dialog" aria-modal="true" aria-labelledby="picture-editor-title"
         :aria-busy="loading">
      <h5 id="picture-editor-title" class="mb-3">Edit picture for {{ vocabularyName }}</h5>
      <div class="picture-editor-row">
        <div class="flex-grow-1">
          <label class="form-label" for="vocabulary-picture-url">Picture URL</label>
          <input id="vocabulary-picture-url" v-model="url" type="url" class="form-control"
                 :class="{ 'is-invalid': error && !validUrl }" placeholder="https://example.com/image.jpg"
                 autocomplete="url" :disabled="loading" @keyup.enter="save">
          <div v-if="error" class="text-danger small mt-2" role="alert">{{ error }}</div>
        </div>
        <div class="picture-preview" aria-label="Picture preview">
          <img v-if="validUrl && !previewError" :src="url.trim()" alt="Vocabulary picture preview"
               @error="previewError = true">
          <span v-else class="text-muted small text-center px-2">
            {{ validUrl && previewError ? 'Preview unavailable' : 'No preview' }}
          </span>
        </div>
      </div>
      <div v-if="loading" class="small text-muted mt-2" role="status" aria-live="polite">
        Updating picture…
      </div>
      <div class="d-flex justify-content-between gap-2 mt-4">
        <button class="btn btn-sm btn-outline-danger" :disabled="loading || !currentPictureUrl" @click="requestRemove">
          Remove picture
        </button>
        <div class="d-flex gap-2">
          <button class="btn btn-sm btn-outline-secondary" :disabled="loading" @click="close">Cancel</button>
          <button class="btn btn-sm btn-primary" :disabled="loading" @click="save">
            {{ loading ? 'Saving…' : 'Save picture' }}
          </button>
        </div>
      </div>
    </div>
  </div>
  <ConfirmationModal ref="removeConfirmation"/>
</template>

<style scoped>
.picture-modal-backdrop {
  position: fixed;
  inset: 0;
  z-index: 1050;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 1rem;
  background: rgba(0, 0, 0, .5);
}

.picture-modal {
  width: min(100%, 620px);
  padding: 1.25rem;
  border-radius: .5rem;
  background: #fff;
  box-shadow: 0 1rem 3rem rgba(0, 0, 0, .2);
}

.picture-editor-row {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.picture-preview {
  width: 112px;
  height: 112px;
  flex: 0 0 112px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  border: 1px solid #dee2e6;
  border-radius: .375rem;
  background: #f8f9fa;
}

.picture-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

@media (max-width: 480px) {
  .picture-editor-row {
    align-items: stretch;
    flex-direction: column;
  }

  .picture-preview {
    align-self: center;
  }
}
</style>
