<template>
  <div style="max-width:920px;margin:0 auto;padding:20px">
    <div v-if="displayFds.length === 0" style="padding:12px;border-radius:8px;background:#fff;box-shadow:0 2px 8px rgba(0,0,0,0.06)">
      No FDs found.
    </div>

    <div style="display:grid;grid-template-columns:repeat(auto-fill,minmax(300px,1fr));gap:16px;margin-top:12px">
      <div
        v-for="fd in displayFds"
        :key="fd.id"
        :id="'fd-' + fd.id"
        @click="toggle(fd.id)"
        :style="cardStyle(fd)"
      >
        <div style="display:flex;justify-content:space-between;align-items:flex-start">
          <div>
            <div style="font-size:14px;color:#666;margin-bottom:6px"><strong>{{ fd.scheme || fd.schemeName || '—' }}</strong></div>
            <div style="font-size:20px;font-weight:700">₹{{ formatCurrency(fd.amount) }}</div>
            <div style="font-size:13px;color:#444;margin-top:6px">
              {{ fd.tenureMonths }}m • {{ fd.interestRate }}% p.a.
            </div>
          </div>
          <div style="text-align:right">
            <div :style="statusStyle(fd.status)">{{ fd.status }}</div>
            <div style="font-size:12px;color:#777;margin-top:8px">Matures</div>
            <div style="font-weight:600">{{ formatDate(fd.maturityDate) }}</div>
          </div>
        </div>

        <div style="margin-top:12px;display:flex;justify-content:space-between;align-items:center">
          <div style="font-size:13px;color:#555">Accrued: ₹{{ formatCurrency(accruedInterest(fd)) }}</div>
          <div style="font-size:13px;color:#555">FD ID: {{ fd.id }}</div>
        </div>

        <transition name="fade">
          <div v-if="isExpanded(fd.id)" style="margin-top:12px;padding:12px;border-radius:8px;background:#fbfbfb;border:1px solid #eee">
            <div style="font-weight:600;margin-bottom:6px">FD Details</div>
            <div style="font-size:13px;color:#444;line-height:1.6">
              <div><strong>FD ID:</strong> {{ fd.id }}</div>
              <div><strong>User ID:</strong> {{ fd.userId }}</div>
              <div><strong>Scheme:</strong> {{ fd.scheme || fd.schemeName || '—' }}</div>
              <div><strong>Amount:</strong> ₹{{ formatCurrency(fd.amount) }}</div>
              <div><strong>Interest Rate:</strong> {{ fd.interestRate }}% p.a.</div>
              <div><strong>Tenure:</strong> {{ fd.tenureMonths }} months</div>
              <div><strong>Start Date:</strong> {{ formatDate(fd.startDate) }}</div>
              <div><strong>Maturity Date:</strong> {{ formatDate(fd.maturityDate) }}</div>
              <div><strong>Accrued Interest:</strong> ₹{{ formatCurrency(accruedInterest(fd)) }}</div>
              <div><strong>Maturity Value:</strong> ₹{{ formatCurrency(maturityValue(fd)) }}</div>
              <div><strong>Status:</strong> {{ fd.status }}</div>
              <div v-if="fd.createdAt"><strong>Booked At:</strong> {{ formatDateTime(fd.createdAt) }}</div>
            </div>
          </div>
        </transition>
      </div>
    </div>
  </div>
</template>

<script>
import { getFds } from '../api/fd'

export default {
  name: 'MyFdAccounts',
  data() {
    return {
      fds: [],
      expandedId: null
    }
  },
  computed: {
    displayFds() {
      return this.fds
    }
  },
  created() {
    this.load()
    this.$on && this.$on('fd:booked', this.onFdBooked)
  },
  methods: {
    async load() {
      try {
        const res = await getFds(1)
        console.log('FD List:', res.data) // check scheme field
        this.fds = Array.isArray(res.data) ? res.data : []
      } catch (err) {
        console.warn('Backend not available, using empty list', err)
        this.fds = []
      }
    },
    onFdBooked(newFd) {
      this.load().then(() => {
        this.$nextTick(() => {
          const el = document.getElementById('fd-' + newFd.id)
          if(el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
        })
      })
    },
    toggle(id) { this.expandedId = this.expandedId === id ? null : id },
    isExpanded(id) { return this.expandedId === id },
    formatCurrency(value) { return Number(value || 0).toLocaleString('en-IN', { maximumFractionDigits: 0 }) },
    formatDate(d) { return d ? new Date(d).toLocaleDateString('en-GB') : '—' },
    formatDateTime(dt) { return dt ? new Date(dt).toLocaleString('en-GB', { hour12: false }) : '—' },

    accruedInterest(fd) {
      const principal = Number(fd.amount || 0)
      const rate = Number(fd.interestRate || 0) / 100
      const start = new Date(fd.startDate)
      const today = new Date()
      const end = new Date(fd.maturityDate)
      const effectiveDate = today < end ? today : end
      const msDiff = effectiveDate - start
      const daysPassed = Math.max(0, Math.floor(msDiff / (1000 * 60 * 60 * 24)))
      const interest = principal * rate * (daysPassed / 365)
      return Math.round(interest)
    },

    maturityValue(fd) {
      return Math.round(Number(fd.amount || 0) + this.accruedInterest(fd))
    },

    cardStyle(fd) {
      return {
        padding: '16px',
        borderRadius: '10px',
        background: '#fff',
        boxShadow: this.isExpanded(fd.id) ? '0 6px 20px rgba(0,0,0,0.10)' : '0 2px 8px rgba(0,0,0,0.06)',
        cursor: 'pointer',
        border: '1px solid #eee',
        transition: 'box-shadow 0.15s ease'
      }
    },
    statusStyle(status) {
      const base = { padding: '6px 8px', borderRadius: '12px', fontSize: '12px', fontWeight: 700 }
      if (status === 'ACTIVE') return Object.assign({}, base, { background: '#e8f5e9', color: '#2e7d32' })
      if (status === 'MATURED') return Object.assign({}, base, { background: '#fff3e0', color: '#ef6c00' })
      if (status === 'BROKEN') return Object.assign({}, base, { background: '#ffebee', color: '#c62828' })
      return Object.assign({}, base, { background: '#f3f4f6', color: '#374151' })
    }
  }
}
</script>

<style scoped>
.fade-enter-active, .fade-leave-active { transition: all .15s ease; }
.fade-enter, .fade-leave-to { opacity: 0; transform: translateY(-6px); }
</style>
