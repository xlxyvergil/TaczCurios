package com.xlxyvergil.tcc.capabilities;

/**
 * 赤毒（Kuva）存储能力。
 *
 * <p>对外只进不出：{@link #canExtract()} 恒为 false，{@link #extract(long, boolean)} 对外永远返回 0。
 * 工作台内部的扣费（洗练 / 揭秘）不走这个接口，直接走方块实体的 {@code consumeKuva}，
 * 保证「谁能花赤毒」只有一处判定。
 *
 * <p>单位是「赤毒」，类型 {@code long}：容量当前恒为 {@link Long#MAX_VALUE}，
 * {@link #getCapacity()} 先留着，以后要限额时不用改接口。
 */
public interface IKuvaStorage {

    /** 当前存有量。 */
    long getKuva();

    /**
     * 直接写入（内部用）：会被钳到 {@code [0, capacity]}，变更后触发 {@code onContentsChanged}。
     * 不做 {@link #insert(long, boolean)} 的「只进不出」限制。
     */
    void setKuva(long amount);

    /** 当前容量上限；目前恒为 {@link Long#MAX_VALUE}。 */
    long getCapacity();

    /**
     * 插入赤毒。
     *
     * @return 实际被接受的量（受容量限制，{@code simulate} 时不改状态）
     */
    long insert(long amount, boolean simulate);

    /**
     * 抽出赤毒。赤毒对外只进不出，{@link #canExtract()} 为 false，因此永远返回 0。
     *
     * @return 实际被抽出的量（恒为 0）
     */
    long extract(long amount, boolean simulate);

    /** 是否允许抽取；恒为 false。 */
    boolean canExtract();

    /** 是否允许插入；恒为 true。 */
    boolean canInsert();
}
