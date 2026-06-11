package com.inventory.system.service;

import com.inventory.system.dto.AnnouncementDTO;
import com.inventory.system.vo.AnnouncementVO;

import java.util.List;

public interface AnnouncementService {

    AnnouncementVO addAnnouncement(Long publisherId, AnnouncementDTO announcementDTO);

    AnnouncementVO updateAnnouncement(Long publisherId, AnnouncementDTO announcementDTO);

    void deleteAnnouncement(Long id);

    List<AnnouncementVO> getAnnouncementList();

    AnnouncementVO getAnnouncementDetail(Long id);
}
