<script>
import {toReadableStatus} from "@/js/utils.js";

export default {
  props: ['cards'],
  methods: {
    toReadableStatus
  }
}
</script>

<template>
  <div class="container p-4 pt-5" id="cards-table-panel">
    <table class="table">
      <thead>
      <tr>
        <th>Word</th>
        <th>Transcription</th>
        <th>Meaning</th>
        <th>Status</th>
        <th>Score</th>
        <th>In Context</th>
        <th>Collocations</th>
        <th style="text-align: right">Actions</th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="card in cards" :key="card.wordId">
        <td>{{ card.lemma }} ({{ card.explanation.partOfSpeech }})</td>
        <td>{{ card.transcription }}</td>
        <td>{{ card.explanation.meaning }}</td>
        <td class="text-nowrap">{{ toReadableStatus(card.status) }}</td>
        <td>{{ card.score }}</td>
        <td>
          <ul class="list-unstyled" v-if="card.explanation.inContext">
            <li v-for="(sentence, index) in card.explanation.inContext" :key="index">
              {{ sentence }}
            </li>
          </ul>
        </td>
        <td>
          <ul class="list-unstyled" v-if="card.explanation.collocations">
            <li v-for="(collocation, index) in card.explanation.collocations" :key="index">
              {{ collocation }}
            </li>
          </ul>
        </td>
        <td style="text-align: right">
          <div class="card-actions">
            <slot name="actions" :row="card"></slot>
          </div>
        </td>
      </tr>
      </tbody>
    </table>
  </div>
</template>

<style scoped>
.card-actions {
  display: inline-flex;
  align-items: center;
  gap: 0.25rem;
}

.card-actions .btn {
  padding: 0 5px !important;
}
</style>
